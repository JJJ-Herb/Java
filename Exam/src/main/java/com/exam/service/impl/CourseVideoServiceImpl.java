package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.BizException;
import com.exam.dto.CourseVideoRequest;
import com.exam.entity.CourseVideo;
import com.exam.mapper.CourseVideoMapper;
import com.exam.service.CourseService;
import com.exam.service.CourseVideoService;
import com.exam.service.VideoStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseVideoServiceImpl extends ServiceImpl<CourseVideoMapper, CourseVideo> implements CourseVideoService {

    private final CourseService courseService;
    private final VideoStorageService videoStorageService;

    @Override
    public List<CourseVideo> listByCourse(Long courseId) {
        return list(new LambdaQueryWrapper<CourseVideo>()
                .eq(CourseVideo::getCourseId, courseId)
                .orderByAsc(CourseVideo::getSortOrder)
                .orderByAsc(CourseVideo::getId));
    }

    @Override
    public Long add(Long courseId, CourseVideoRequest req, Long publisherId) {
        courseService.getOwnedOrThrow(courseId, publisherId);
        CourseVideo v = new CourseVideo();
        v.setCourseId(courseId);
        v.setTitle(req.getTitle());
        v.setVideoUrl(req.getVideoUrl());
        v.setDurationSec(req.getDurationSec() != null ? req.getDurationSec() : 0);
        v.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        save(v);
        return v.getId();
    }

    @Override
    public void update(Long videoId, CourseVideoRequest req, Long publisherId) {
        CourseVideo v = getById(videoId);
        if (v == null) {
            throw new BizException("视频不存在");
        }
        courseService.getOwnedOrThrow(v.getCourseId(), publisherId);
        String oldUrl = v.getVideoUrl();
        String newUrl = req.getVideoUrl();
        if (oldUrl != null && !oldUrl.equals(newUrl)) {
            log.info("[课程视频-服务] 更新视频地址，尝试删除旧本地文件 | videoId={} | oldUrl={}", videoId, oldUrl);
            videoStorageService.deleteIfLocal(oldUrl);
        }
        v.setTitle(req.getTitle());
        v.setVideoUrl(newUrl);
        v.setDurationSec(req.getDurationSec() != null ? req.getDurationSec() : 0);
        v.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        updateById(v);
    }

    @Override
    public void delete(Long videoId, Long publisherId) {
        CourseVideo v = getById(videoId);
        if (v == null) {
            throw new BizException("视频不存在");
        }
        courseService.getOwnedOrThrow(v.getCourseId(), publisherId);
        log.info("[课程视频-服务] 删除视频记录并清理本地文件 | videoId={} | videoUrl={}", videoId, v.getVideoUrl());
        videoStorageService.deleteIfLocal(v.getVideoUrl());
        removeById(videoId);
    }
}
