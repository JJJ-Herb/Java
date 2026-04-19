package com.exam.dto;

import com.exam.entity.enums.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class ExamPaperQuestionView {
    private Long id;
    private QuestionType type;
    private String content;
    private Integer score;
    private Integer sortOrder;
    private List<ExamPaperOptionView> options;
}
