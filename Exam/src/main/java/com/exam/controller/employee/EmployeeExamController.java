package com.exam.controller.employee;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.dto.*;
import com.exam.entity.Exam;
import com.exam.entity.ExamRecord;
import com.exam.security.ExamUserDetails;
import com.exam.service.EmployeeExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeExamController {

    private final EmployeeExamService employeeExamService;

    @GetMapping("/exams")
    public Result<PageResult<Exam>> examPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        SecurityUtils.currentUser();
        Page<Exam> p = employeeExamService.pagePublished(current, size);
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @GetMapping("/exams/{examId}/paper")
    public Result<ExamPaperResponse> paper(@PathVariable Long examId) {
        ExamUserDetails u = SecurityUtils.currentUser();
        log.info("[员工考试] 收到取卷请求 | examId={} | userId={}", examId, u.getUserId());
        ExamPaperResponse body = employeeExamService.getPaper(examId);
        int n = body.getQuestions() == null ? 0 : body.getQuestions().size();
        log.info("[员工考试] 取卷即将返回 JSON | examId={} | title={} | questionCount={}", examId, body.getTitle(), n);
        return Result.ok(body);
    }

    @PostMapping("/exams/{examId}/start")
    public Result<ExamStartResponse> start(@PathVariable Long examId) {
        ExamUserDetails u = SecurityUtils.currentUser();
        ExamStartResponse r = employeeExamService.startExam(examId, u.getUserId());
        log.info("[员工考试] 开考 | examId={} | userId={} | recordId={}", examId, u.getUserId(), r.getRecordId());
        return Result.ok(r);
    }

    @PostMapping("/exams/submit")
    public Result<ExamSubmitResultResponse> submit(@Valid @RequestBody ExamSubmitRequest request) {
        ExamUserDetails u = SecurityUtils.currentUser();
        ExamSubmitResultResponse r = employeeExamService.submit(request, u.getUserId());
        log.info("[员工考试] 交卷 | recordId={} | userId={} | score={} | passed={}",
                request.getRecordId(), u.getUserId(), r.getScore(), r.isPassed());
        return Result.ok(r);
    }

    @GetMapping("/exam-records")
    public Result<PageResult<ExamRecord>> myRecords(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Page<ExamRecord> p = employeeExamService.myRecords(current, size, u.getUserId());
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @GetMapping("/exam-records/{recordId}")
    public Result<ExamRecordDetailResponse> recordDetail(@PathVariable Long recordId) {
        ExamUserDetails u = SecurityUtils.currentUser();
        ExamRecordDetailResponse d = employeeExamService.recordDetail(recordId, u.getUserId());
        log.debug("[员工考试] 查看答卷详情 | recordId={} | userId={}", recordId, u.getUserId());
        return Result.ok(d);
    }
}
