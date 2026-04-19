package com.exam.dto;

import lombok.Data;

@Data
public class ExamPaperOptionView {
    private Long id;
    private String optionLabel;
    private String content;
    private Integer sortOrder;
}
