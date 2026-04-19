package com.exam.controller.employee;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.dto.CourseDetailEmployeeResponse;
import com.exam.dto.PageResult;
import com.exam.entity.Course;
import com.exam.service.EmployeeCourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/employee/courses")
@RequiredArgsConstructor
public class EmployeeCourseController {

    private final EmployeeCourseService employeeCourseService;

    @GetMapping
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        SecurityUtils.currentUser();
        Page<Course> p = employeeCourseService.pagePublished(current, size);
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<CourseDetailEmployeeResponse> detail(@PathVariable Long id) {
        SecurityUtils.currentUser();
        CourseDetailEmployeeResponse d = employeeCourseService.getPublishedDetail(id);
        log.debug("[员工课程] 查看课程详情 | courseId={} | videoCount={}",
                id, d.getVideos() != null ? d.getVideos().size() : 0);
        return Result.ok(d);
    }
}
