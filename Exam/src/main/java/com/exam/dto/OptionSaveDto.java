package com.exam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OptionSaveDto {
    @NotBlank
    private String optionLabel;
    @NotBlank
    private String content;
    private Integer correct;
    private Integer sortOrder;
}
