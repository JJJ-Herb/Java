package com.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.dto.CourseVideoRequest;
import com.exam.entity.CourseVideo;

import java.util.List;

public interface CourseVideoService extends IService<CourseVideo> {

    List<CourseVideo> listByCourse(Long courseId);

    Long add(Long courseId, CourseVideoRequest req, Long publisherId);

    void update(Long videoId, CourseVideoRequest req, Long publisherId);

    void delete(Long videoId, Long publisherId);
}
