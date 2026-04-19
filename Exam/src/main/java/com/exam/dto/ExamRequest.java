package com.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamRequest {
    private Long courseId;
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private Integer durationMinutes;
    @NotNull
    private Integer passScore;
}
