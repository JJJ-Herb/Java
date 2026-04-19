package com.exam.dto;

import com.exam.entity.Course;
import com.exam.entity.CourseVideo;
import lombok.Data;

import java.util.List;

@Data
public class CourseDetailEmployeeResponse {
    private Course course;
    private List<CourseVideo> videos;
}
