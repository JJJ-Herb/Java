package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.BizException;
import com.exam.dto.ExamDetailManagerResponse;
import com.exam.dto.ExamRequest;
import com.exam.dto.OptionSaveDto;
import com.exam.dto.QuestionSaveDto;
import com.exam.entity.Exam;
import com.exam.entity.ExamAnswer;
import com.exam.entity.ExamOption;
import com.exam.entity.ExamQuestion;
import com.exam.entity.enums.QuestionType;
import com.exam.mapper.ExamAnswerMapper;
import com.exam.mapper.ExamMapper;
import com.exam.mapper.ExamOptionMapper;
import com.exam.mapper.ExamQuestionMapper;
import com.exam.service.CourseService;
import com.exam.service.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    private final ExamQuestionMapper examQuestionMapper;
    private final ExamOptionMapper examOptionMapper;
    private final ExamAnswerMapper examAnswerMapper;
    private final CourseService courseService;

    @Override
    public Long create(ExamRequest req, Long publisherId) {
        if (req.getCourseId() != null) {
            courseService.getOwnedOrThrow(req.getCourseId(), publisherId);
        }
        Exam e = new Exam();
        e.setCourseId(req.getCourseId());
        e.setTitle(req.getTitle());
        e.setDescription(req.getDescription());
        e.setPublisherId(publisherId);
        e.setDurationMinutes(req.getDurationMinutes());
        e.setPassScore(req.getPassScore());
        e.setTotalScore(0);
        e.setPublished(0);
        save(e);
        return e.getId();
    }

    @Override
    public void update(Long id, ExamRequest req, Long publisherId) {
        Exam e = getOwnedOrThrow(id, publisherId);
        if (req.getCourseId() != null) {
            courseService.getOwnedOrThrow(req.getCourseId(), publisherId);
        }
        e.setCourseId(req.getCourseId());
        e.setTitle(req.getTitle());
        e.setDescription(req.getDescription());
        e.setDurationMinutes(req.getDurationMinutes());
        e.setPassScore(req.getPassScore());
        updateById(e);
    }

    @Override
    public void delete(Long id, Long publisherId) {
        getOwnedOrThrow(id, publisherId);
        List<ExamQuestion> qs = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
        if (!qs.isEmpty()) {
            List<Long> qids = qs.stream().map(ExamQuestion::getId).toList();
            examAnswerMapper.delete(new LambdaQueryWrapper<ExamAnswer>().in(ExamAnswer::getQuestionId, qids));
        }
        for (ExamQuestion q : qs) {
            examOptionMapper.delete(new LambdaQueryWrapper<ExamOption>().eq(ExamOption::getQuestionId, q.getId()));
        }
        examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
        removeById(id);
        log.info("[考试-服务] 考试及题目已从数据库删除 | examId={}", id);
    }

    @Override
    public void publish(Long id, boolean published, Long publisherId) {
        Exam e = getOwnedOrThrow(id, publisherId);
        if (published) {
            if (e.getTotalScore() == null || e.getTotalScore() <= 0) {
                throw new BizException("请先配置题目且总分大于0后再发布");
            }
            List<ExamQuestion> qs = examQuestionMapper.selectList(
                    new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
            if (qs.isEmpty()) {
                throw new BizException("发布前请至少添加一道题目");
            }
            int sumScores = qs.stream().mapToInt(q -> q.getScore() != null ? q.getScore() : 0).sum();
            if (!Objects.equals(e.getTotalScore(), sumScores)) {
                throw new BizException("题目分值之和与考试总分不一致，请重新保存题目后再发布");
            }
        }
        e.setPublished(published ? 1 : 0);
        updateById(e);
    }

    @Override
    public Page<Exam> pageMine(long current, long size, Long publisherId) {
        return page(new Page<>(current, size),
                new LambdaQueryWrapper<Exam>()
                        .eq(Exam::getPublisherId, publisherId)
                        .orderByDesc(Exam::getId));
    }

    @Override
    public Exam getOwnedOrThrow(Long id, Long publisherId) {
        Exam e = getById(id);
        if (e == null || !e.getPublisherId().equals(publisherId)) {
            throw new BizException("考试不存在或无权操作");
        }
        return e;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceQuestions(Long examId, List<QuestionSaveDto> questions, Long publisherId) {
        getOwnedOrThrow(examId, publisherId);
        validateQuestions(questions);
        List<ExamQuestion> oldQs = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, examId));
        if (!oldQs.isEmpty()) {
            List<Long> oldQuestionIds = oldQs.stream().map(ExamQuestion::getId).toList();
            examAnswerMapper.delete(new LambdaQueryWrapper<ExamAnswer>().in(ExamAnswer::getQuestionId, oldQuestionIds));
            log.info("[考试-服务] 全量替换题目前已清理关联答题明细 | examId={} | questionCount={}",
                    examId, oldQuestionIds.size());
        }
        for (ExamQuestion q : oldQs) {
            examOptionMapper.delete(new LambdaQueryWrapper<ExamOption>().eq(ExamOption::getQuestionId, q.getId()));
        }
        examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, examId));

        int total = 0;
        int order = 0;
        for (QuestionSaveDto dto : questions) {
            ExamQuestion q = new ExamQuestion();
            q.setExamId(examId);
            q.setType(dto.getType());
            q.setContent(dto.getContent());
            q.setScore(dto.getScore());
            q.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : order++);
            examQuestionMapper.insert(q);
            total += dto.getScore();

            if (dto.getOptions() != null) {
                int oOrder = 0;
                for (OptionSaveDto od : dto.getOptions()) {
                    ExamOption opt = new ExamOption();
                    opt.setQuestionId(q.getId());
                    opt.setOptionLabel(od.getOptionLabel());
                    opt.setContent(od.getContent());
                    opt.setCorrect(od.getCorrect() != null && od.getCorrect() == 1 ? 1 : 0);
                    opt.setSortOrder(od.getSortOrder() != null ? od.getSortOrder() : oOrder++);
                    examOptionMapper.insert(opt);
                }
            }
        }

        Exam e = getById(examId);
        e.setTotalScore(total);
        updateById(e);
        log.info("[考试-服务] 题目全量替换完成 | examId={} | questionCount={} | totalScore={}",
                examId, questions.size(), total);
    }

    private void validateQuestions(List<QuestionSaveDto> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new BizException("题目列表不能为空");
        }
        for (QuestionSaveDto dto : questions) {
            if (dto.getType() == QuestionType.SINGLE || dto.getType() == QuestionType.MULTIPLE) {
                if (dto.getOptions() == null || dto.getOptions().isEmpty()) {
                    throw new BizException("客观题必须包含选项");
                }
                long correctCount = dto.getOptions().stream()
                        .filter(o -> o.getCorrect() != null && o.getCorrect() == 1)
                        .count();
                if (dto.getType() == QuestionType.SINGLE && correctCount != 1) {
                    throw new BizException("单选题必须且仅能有一个正确答案");
                }
                if (dto.getType() == QuestionType.MULTIPLE && correctCount < 1) {
                    throw new BizException("多选题至少有一个正确答案");
                }
            }
        }
    }

    @Override
    public ExamDetailManagerResponse getManagerDetail(Long id, Long publisherId) {
        Exam e = getOwnedOrThrow(id, publisherId);
        ExamDetailManagerResponse resp = new ExamDetailManagerResponse();
        resp.setExam(e);
        List<ExamQuestion> qs = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, id)
                        .orderByAsc(ExamQuestion::getSortOrder)
                        .orderByAsc(ExamQuestion::getId));
        List<ExamDetailManagerResponse.QuestionRow> rows = new ArrayList<>();
        for (ExamQuestion q : qs) {
            ExamDetailManagerResponse.QuestionRow row = new ExamDetailManagerResponse.QuestionRow();
            row.setId(q.getId());
            row.setType(q.getType());
            row.setContent(q.getContent());
            row.setScore(q.getScore());
            row.setSortOrder(q.getSortOrder());
            List<ExamOption> opts = examOptionMapper.selectList(
                    new LambdaQueryWrapper<ExamOption>()
                            .eq(ExamOption::getQuestionId, q.getId())
                            .orderByAsc(ExamOption::getSortOrder)
                            .orderByAsc(ExamOption::getId));
            row.setOptions(opts);
            rows.add(row);
        }
        resp.setQuestions(rows);
        return resp;
    }
}
