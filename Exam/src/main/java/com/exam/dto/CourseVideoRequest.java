package com.exam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseVideoRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String videoUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
