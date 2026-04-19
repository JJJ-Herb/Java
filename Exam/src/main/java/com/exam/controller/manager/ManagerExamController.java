package com.exam.controller.manager;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.dto.ExamDetailManagerResponse;
import com.exam.dto.ExamRequest;
import com.exam.dto.PageResult;
import com.exam.dto.QuestionsBatchRequest;
import com.exam.entity.Exam;
import com.exam.security.ExamUserDetails;
import com.exam.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/manager/exams")
@RequiredArgsConstructor
public class ManagerExamController {

    private final ExamService examService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ExamRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Long id = examService.create(req, u.getUserId());
        log.info("[考试] 新建考试 | examId={} | publisherId={} | title={}", id, u.getUserId(), req.getTitle());
        return Result.ok(id);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ExamRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        examService.update(id, req, u.getUserId());
        log.info("[考试] 更新考试 | examId={} | operatorId={}", id, u.getUserId());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ExamUserDetails u = SecurityUtils.currentUser();
        examService.delete(id, u.getUserId());
        log.info("[考试] 删除考试 | examId={} | operatorId={}", id, u.getUserId());
        return Result.ok();
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestParam boolean published) {
        ExamUserDetails u = SecurityUtils.currentUser();
        examService.publish(id, published, u.getUserId());
        log.info("[考试] 发布状态变更 | examId={} | published={} | operatorId={}", id, published, u.getUserId());
        return Result.ok();
    }

    @PostMapping("/{id}/questions")
    public Result<Void> saveQuestions(@PathVariable Long id, @Valid @RequestBody QuestionsBatchRequest body) {
        ExamUserDetails u = SecurityUtils.currentUser();
        examService.replaceQuestions(id, body.getQuestions(), u.getUserId());
        log.info("[考试] 全量保存题目 | examId={} | operatorId={} | questionCount={}",
                id, u.getUserId(), body.getQuestions() != null ? body.getQuestions().size() : 0);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<ExamDetailManagerResponse> detail(@PathVariable Long id) {
        ExamUserDetails u = SecurityUtils.currentUser();
        return Result.ok(examService.getManagerDetail(id, u.getUserId()));
    }

    @GetMapping
    public Result<PageResult<Exam>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Page<Exam> p = examService.pageMine(current, size, u.getUserId());
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }
}
