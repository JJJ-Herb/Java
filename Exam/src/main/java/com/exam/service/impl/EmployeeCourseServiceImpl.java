package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.BizException;
import com.exam.dto.CourseDetailEmployeeResponse;
import com.exam.entity.Course;
import com.exam.entity.CourseVideo;
import com.exam.mapper.CourseMapper;
import com.exam.mapper.CourseVideoMapper;
import com.exam.service.EmployeeCourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeCourseServiceImpl implements EmployeeCourseService {

    private final CourseMapper courseMapper;
    private final CourseVideoMapper courseVideoMapper;

    @Override
    public Page<Course> pagePublished(long current, long size) {
        return courseMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<Course>()
                        .eq(Course::getPublished, 1)
                        .orderByDesc(Course::getId));
    }

    @Override
    public CourseDetailEmployeeResponse getPublishedDetail(Long courseId) {
        Course c = courseMapper.selectById(courseId);
        if (c == null || c.getPublished() == null || c.getPublished() != 1) {
            throw new BizException("课程不存在或未发布");
        }
        List<CourseVideo> videos = courseVideoMapper.selectList(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByAsc(CourseVideo::getSortOrder)
                        .orderByAsc(CourseVideo::getId));
        CourseDetailEmployeeResponse r = new CourseDetailEmployeeResponse();
        r.setCourse(c);
        r.setVideos(videos);
        log.debug("[员工课程-服务] 加载已发布课程详情 | courseId={} | videoCount={}", courseId, videos.size());
        return r;
    }
}
