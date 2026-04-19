package com.exam.dto;

import com.exam.entity.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionSaveDto {
    @NotNull
    private QuestionType type;
    @NotBlank
    private String content;
    @NotNull
    private Integer score;
    private Integer sortOrder;
    @Valid
    private List<OptionSaveDto> options;
}
