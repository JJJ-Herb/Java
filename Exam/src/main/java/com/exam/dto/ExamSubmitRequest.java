package com.exam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ExamSubmitRequest {
    @NotNull
    private Long recordId;
    @Valid
    @NotNull
    private List<SubmitAnswerItem> answers;
}
