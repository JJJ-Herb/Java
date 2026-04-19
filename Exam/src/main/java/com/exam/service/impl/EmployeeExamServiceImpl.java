package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.BizException;
import com.exam.dto.*;
import com.exam.entity.*;
import com.exam.entity.enums.ExamRecordStatus;
import com.exam.entity.enums.QuestionType;
import com.exam.mapper.*;
import com.exam.service.EmployeeExamService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeExamServiceImpl implements EmployeeExamService {

    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamOptionMapper examOptionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final ExamAnswerMapper examAnswerMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Page<Exam> pagePublished(long current, long size) {
        return examMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<Exam>()
                        .eq(Exam::getPublished, 1)
                        .orderByDesc(Exam::getId));
    }

    @Override
    public ExamPaperResponse getPaper(Long examId) {
        log.info("[员工考试-服务] 开始加载试卷 | examId={}", examId);
        Exam exam = examMapper.selectById(examId);
        if (exam == null || exam.getPublished() == null || exam.getPublished() != 1) {
            log.warn("[员工考试-服务] 取卷被拒绝 | examId={} | reason=不存在或未发布", examId);
            throw new BizException("考试不存在或未发布");
        }
        ExamPaperResponse resp = new ExamPaperResponse();
        resp.setExamId(exam.getId());
        resp.setTitle(exam.getTitle());
        resp.setDescription(exam.getDescription());
        resp.setDurationMinutes(exam.getDurationMinutes());
        resp.setPassScore(exam.getPassScore());
        resp.setTotalScore(exam.getTotalScore());
        resp.setCourseId(exam.getCourseId());

        List<ExamQuestion> qs = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
                        .orderByAsc(ExamQuestion::getSortOrder)
                        .orderByAsc(ExamQuestion::getId));
        if (qs.isEmpty()) {
            throw new BizException("试卷题目为空，请联系管理员检查该考试配置");
        }
        List<ExamPaperQuestionView> qviews = new ArrayList<>();
        for (ExamQuestion q : qs) {
            ExamPaperQuestionView qv = new ExamPaperQuestionView();
            qv.setId(q.getId());
            qv.setType(q.getType());
            qv.setContent(q.getContent());
            qv.setScore(q.getScore());
            qv.setSortOrder(q.getSortOrder());
            List<ExamOption> opts = examOptionMapper.selectList(
                    new LambdaQueryWrapper<ExamOption>()
                            .eq(ExamOption::getQuestionId, q.getId())
                            .orderByAsc(ExamOption::getSortOrder)
                            .orderByAsc(ExamOption::getId));
            List<ExamPaperOptionView> ovs = new ArrayList<>();
            for (ExamOption o : opts) {
                ExamPaperOptionView ov = new ExamPaperOptionView();
                ov.setId(o.getId());
                ov.setOptionLabel(o.getOptionLabel());
                ov.setContent(o.getContent());
                ov.setSortOrder(o.getSortOrder());
                ovs.add(ov);
            }
            qv.setOptions(ovs);
            qviews.add(qv);
        }
        resp.setQuestions(qviews);
        log.info("[员工考试-服务] 加载试卷成功 | examId={} | questionCount={}", examId, qviews.size());
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamStartResponse startExam(Long examId, Long userId) {
        Exam exam = examMapper.selectById(examId);
        if (exam == null || exam.getPublished() == null || exam.getPublished() != 1) {
            throw new BizException("考试不存在或未发布");
        }
        ExamRecord existing = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getUserId, userId)
                        .eq(ExamRecord::getStatus, ExamRecordStatus.IN_PROGRESS)
                        .last("LIMIT 1"));
        if (existing != null) {
            log.debug("[员工考试-服务] 复用未交卷记录 | recordId={} | examId={} | userId={}",
                    existing.getId(), examId, userId);
            return new ExamStartResponse(existing.getId(), examId, existing.getStartTime());
        }
        ExamRecord r = new ExamRecord();
        r.setExamId(examId);
        r.setUserId(userId);
        r.setStatus(ExamRecordStatus.IN_PROGRESS);
        r.setStartTime(LocalDateTime.now());
        examRecordMapper.insert(r);
        log.info("[员工考试-服务] 新建答题记录 | recordId={} | examId={} | userId={}", r.getId(), examId, userId);
        return new ExamStartResponse(r.getId(), examId, r.getStartTime());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamSubmitResultResponse submit(ExamSubmitRequest request, Long userId) {
        ExamRecord record = examRecordMapper.selectById(request.getRecordId());
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("答卷不存在或无权操作");
        }
        if (record.getStatus() == ExamRecordStatus.SUBMITTED) {
            throw new BizException("已交卷，不能重复提交");
        }
        Exam exam = examMapper.selectById(record.getExamId());
        if (exam == null) {
            throw new BizException("考试不存在");
        }
        if (record.getStartTime() != null && exam.getDurationMinutes() != null && exam.getDurationMinutes() > 0) {
            if (LocalDateTime.now().isAfter(record.getStartTime().plusMinutes(exam.getDurationMinutes()))) {
                throw new BizException("已超过考试时长，无法交卷");
            }
        }

        List<ExamQuestion> questions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, record.getExamId()));

        Map<Long, SubmitAnswerItem> byQuestion = new LinkedHashMap<>();
        if (request.getAnswers() != null) {
            for (SubmitAnswerItem item : request.getAnswers()) {
                if (item.getQuestionId() != null) {
                    byQuestion.put(item.getQuestionId(), item);
                }
            }
        }

        examAnswerMapper.delete(new LambdaQueryWrapper<ExamAnswer>().eq(ExamAnswer::getRecordId, record.getId()));

        int totalScore = 0;
        for (ExamQuestion q : questions) {
            SubmitAnswerItem item = byQuestion.get(q.getId());
            String choice = item != null && item.getUserChoice() != null ? item.getUserChoice() : "";
            ExamAnswer ans = new ExamAnswer();
            ans.setRecordId(record.getId());
            ans.setQuestionId(q.getId());
            ans.setUserChoice(choice);

            if (q.getType() == QuestionType.ESSAY) {
                ans.setGradedScore(null);
            } else {
                List<Long> selected = parseOptionIds(choice);
                Set<Long> correctIds = examOptionMapper.selectList(
                                new LambdaQueryWrapper<ExamOption>()
                                        .eq(ExamOption::getQuestionId, q.getId())
                                        .eq(ExamOption::getCorrect, 1))
                        .stream()
                        .map(ExamOption::getId)
                        .collect(Collectors.toCollection(TreeSet::new));
                Set<Long> selectedSet = new TreeSet<>(selected);
                boolean ok = correctIds.equals(selectedSet);
                int pts = ok ? q.getScore() : 0;
                ans.setGradedScore(pts);
                totalScore += pts;
            }
            examAnswerMapper.insert(ans);
        }

        record.setScore(totalScore);
        record.setPassed(totalScore >= exam.getPassScore() ? 1 : 0);
        record.setStatus(ExamRecordStatus.SUBMITTED);
        record.setSubmitTime(LocalDateTime.now());
        examRecordMapper.updateById(record);

        log.info("[员工考试-服务] 交卷判分完成落库 | recordId={} | examId={} | userId={} | score={} | passScore={} | passed={}",
                record.getId(), record.getExamId(), userId, totalScore, exam.getPassScore(), record.getPassed() == 1);
        return new ExamSubmitResultResponse(totalScore, exam.getPassScore(), record.getPassed() == 1);
    }

    private List<Long> parseOptionIds(String userChoice) {
        if (userChoice == null || userChoice.isBlank()) {
            return List.of();
        }
        String t = userChoice.trim();
        try {
            if (t.startsWith("[")) {
                JsonNode arr = objectMapper.readTree(t);
                List<Long> out = new ArrayList<>();
                if (arr.isArray()) {
                    for (JsonNode n : arr) {
                        if (n.isNumber()) {
                            out.add(n.asLong());
                        } else if (n.isTextual()) {
                            out.add(Long.parseLong(n.asText()));
                        }
                    }
                }
                return out;
            }
            return List.of(Long.parseLong(t));
        } catch (Exception e) {
            return List.of();
        }
    }

    @Override
    public Page<ExamRecord> myRecords(long current, long size, Long userId) {
        return examRecordMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getUserId, userId)
                        .orderByDesc(ExamRecord::getId));
    }

    @Override
    public ExamRecordDetailResponse recordDetail(Long recordId, Long userId) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("记录不存在或无权查看");
        }
        Exam exam = examMapper.selectById(record.getExamId());
        List<ExamAnswer> answers = examAnswerMapper.selectList(
                new LambdaQueryWrapper<ExamAnswer>().eq(ExamAnswer::getRecordId, recordId));

        ExamRecordDetailResponse resp = new ExamRecordDetailResponse();
        resp.setRecord(record);
        resp.setExamTitle(exam != null ? exam.getTitle() : "");
        List<ExamRecordDetailResponse.AnswerWithQuestion> list = new ArrayList<>();
        for (ExamAnswer a : answers) {
            ExamQuestion q = examQuestionMapper.selectById(a.getQuestionId());
            ExamRecordDetailResponse.AnswerWithQuestion row = new ExamRecordDetailResponse.AnswerWithQuestion();
            row.setQuestionId(a.getQuestionId());
            row.setQuestionContent(q != null ? q.getContent() : "");
            row.setUserChoice(a.getUserChoice());
            row.setGradedScore(a.getGradedScore());
            row.setQuestionScore(q != null ? q.getScore() : null);
            row.setRaw(a);
            list.add(row);
        }
        resp.setAnswers(list);
        return resp;
    }
}
