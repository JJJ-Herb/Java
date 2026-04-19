package com.exam.dto;

import com.exam.entity.Exam;
import com.exam.entity.ExamOption;
import com.exam.entity.enums.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class ExamDetailManagerResponse {
    private Exam exam;
    private List<QuestionRow> questions;

    @Data
    public static class QuestionRow {
        private Long id;
        private QuestionType type;
        private String content;
        private Integer score;
        private Integer sortOrder;
        private List<ExamOption> options;
    }
}
