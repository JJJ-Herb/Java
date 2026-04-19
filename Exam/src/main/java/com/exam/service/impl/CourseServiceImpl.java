package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.BizException;
import com.exam.dto.CourseRequest;
import com.exam.entity.Course;
import com.exam.mapper.CourseMapper;
import com.exam.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public Long create(CourseRequest req, Long publisherId) {
        Course c = new Course();
        c.setTitle(req.getTitle());
        c.setDescription(req.getDescription());
        c.setCoverUrl(req.getCoverUrl());
        c.setPublisherId(publisherId);
        c.setPublished(0);
        save(c);
        return c.getId();
    }

    @Override
    public void update(Long id, CourseRequest req, Long publisherId) {
        Course c = getOwnedOrThrow(id, publisherId);
        c.setTitle(req.getTitle());
        c.setDescription(req.getDescription());
        c.setCoverUrl(req.getCoverUrl());
        updateById(c);
    }

    @Override
    public void delete(Long id, Long publisherId) {
        getOwnedOrThrow(id, publisherId);
        removeById(id);
        log.info("[课程-服务] 已从数据库删除课程 | courseId={}", id);
    }

    @Override
    public void publish(Long id, boolean published, Long publisherId) {
        Course c = getOwnedOrThrow(id, publisherId);
        c.setPublished(published ? 1 : 0);
        updateById(c);
    }

    @Override
    public Page<Course> pageMine(long current, long size, Long publisherId) {
        return page(new Page<>(current, size),
                new LambdaQueryWrapper<Course>()
                        .eq(Course::getPublisherId, publisherId)
                        .orderByDesc(Course::getId));
    }

    @Override
    public Course getOwnedOrThrow(Long id, Long publisherId) {
        Course c = getById(id);
        if (c == null || !c.getPublisherId().equals(publisherId)) {
            throw new BizException("课程不存在或无权操作");
        }
        return c;
    }
}
