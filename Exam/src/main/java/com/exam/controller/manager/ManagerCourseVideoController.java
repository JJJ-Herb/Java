package com.exam.controller.manager;

import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.common.BizException;
import com.exam.dto.CourseVideoRequest;
import com.exam.dto.VideoUploadResponse;
import com.exam.entity.CourseVideo;
import com.exam.security.ExamUserDetails;
import com.exam.service.CourseService;
import com.exam.service.CourseVideoService;
import com.exam.service.VideoStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/manager/courses/{courseId}/videos")
@RequiredArgsConstructor
public class ManagerCourseVideoController {

    private final CourseVideoService courseVideoService;
    private final CourseService courseService;
    private final VideoStorageService videoStorageService;

    @GetMapping
    public Result<List<CourseVideo>> list(@PathVariable Long courseId) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseService.getOwnedOrThrow(courseId, u.getUserId());
        return Result.ok(courseVideoService.listByCourse(courseId));
    }

    @PostMapping
    public Result<Long> add(@PathVariable Long courseId, @Valid @RequestBody CourseVideoRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        Long id = courseVideoService.add(courseId, req, u.getUserId());
        log.info("[课程视频] JSON方式新增 | videoId={} | courseId={} | operatorId={}", id, courseId, u.getUserId());
        return Result.ok(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<VideoUploadResponse> upload(
            @PathVariable Long courseId,
            @RequestPart("file") MultipartFile file,
            @RequestParam String title,
            @RequestParam(required = false) Integer durationSec,
            @RequestParam(required = false) Integer sortOrder) {
        ExamUserDetails u = SecurityUtils.currentUser();
        if (title == null || title.isBlank()) {
            throw new BizException("标题不能为空");
        }
        String originalName = file.getOriginalFilename();
        String videoUrl = videoStorageService.save(file);
        CourseVideoRequest req = new CourseVideoRequest();
        req.setTitle(title.trim());
        req.setVideoUrl(videoUrl);
        req.setDurationSec(durationSec != null ? durationSec : 0);
        req.setSortOrder(sortOrder != null ? sortOrder : 0);
        Long id = courseVideoService.add(courseId, req, u.getUserId());
        log.info("[课程视频] 本地上传完成 | videoId={} | courseId={} | operatorId={} | videoUrl={} | originalFilename={}",
                id, courseId, u.getUserId(), videoUrl, originalName);
        return Result.ok(new VideoUploadResponse(id, videoUrl, req.getTitle()));
    }

    @PutMapping("/{videoId}")
    public Result<Void> update(
            @PathVariable Long courseId,
            @PathVariable Long videoId,
            @Valid @RequestBody CourseVideoRequest req) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseVideoService.update(videoId, req, u.getUserId());
        log.info("[课程视频] 更新 | videoId={} | courseId={} | operatorId={}", videoId, courseId, u.getUserId());
        return Result.ok();
    }

    @DeleteMapping("/{videoId}")
    public Result<Void> delete(@PathVariable Long courseId, @PathVariable Long videoId) {
        ExamUserDetails u = SecurityUtils.currentUser();
        courseVideoService.delete(videoId, u.getUserId());
        log.info("[课程视频] 删除 | videoId={} | courseId={} | operatorId={}", videoId, courseId, u.getUserId());
        return Result.ok();
    }
}
