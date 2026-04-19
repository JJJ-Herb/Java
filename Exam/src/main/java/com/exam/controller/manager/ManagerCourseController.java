package com.exam.controller.manager;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.dto.CourseRequest;
import com.exam.dto.PageResult;
import com.exam.entity.Course;
import com.exam.security.ExamUserDetails;
import com.exam.service.CourseService;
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
@RequestMapping("/api/manager/courses")
@RequiredArgsConstructor
public class ManagerCourseController {

    private final CourseService courseService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody CourseRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Long id = courseService.create(req, u.getUserId());
        log.info("[课程] 新建课程 | courseId={} | publisherId={} | title={}", id, u.getUserId(), req.getTitle());
        return Result.ok(id);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CourseRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseService.update(id, req, u.getUserId());
        log.info("[课程] 更新课程 | courseId={} | operatorId={}", id, u.getUserId());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseService.delete(id, u.getUserId());
        log.info("[课程] 删除课程 | courseId={} | operatorId={}", id, u.getUserId());
        return Result.ok();
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestParam boolean published) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseService.publish(id, published, u.getUserId());
        log.info("[课程] 发布状态变更 | courseId={} | published={} | operatorId={}", id, published, u.getUserId());
        return Result.ok();
    }

    @GetMapping
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Page<Course> p = courseService.pageMine(current, size, u.getUserId());
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Course> get(@PathVariable Long id) {
        ExamUserDetails u = SecurityUtils.currentUser();
        return Result.ok(courseService.getOwnedOrThrow(id, u.getUserId()));
    }
}
