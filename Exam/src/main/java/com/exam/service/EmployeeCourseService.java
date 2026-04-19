package com.exam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.dto.CourseDetailEmployeeResponse;
import com.exam.entity.Course;

public interface EmployeeCourseService {

    Page<Course> pagePublished(long current, long size);

    CourseDetailEmployeeResponse getPublishedDetail(Long courseId);
}
