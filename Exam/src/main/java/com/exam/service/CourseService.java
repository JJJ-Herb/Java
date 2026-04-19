package com.exam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.dto.CourseRequest;
import com.exam.entity.Course;

public interface CourseService extends IService<Course> {

    Long create(CourseRequest req, Long publisherId);

    void update(Long id, CourseRequest req, Long publisherId);

    void delete(Long id, Long publisherId);

    void publish(Long id, boolean published, Long publisherId);

    Page<Course> pageMine(long current, long size, Long publisherId);

    Course getOwnedOrThrow(Long id, Long publisherId);
}
