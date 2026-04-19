package com.exam.dto;

import com.exam.entity.ExamAnswer;
import com.exam.entity.ExamRecord;
import lombok.Data;

import java.util.List;

@Data
public class ExamRecordDetailResponse {
    private ExamRecord record;
    private String examTitle;
    private List<AnswerWithQuestion> answers;

    @Data
    public static class AnswerWithQuestion {
        private Long questionId;
        private String questionContent;
        private String userChoice;
        private Integer gradedScore;
        private Integer questionScore;
        private ExamAnswer raw;
    }
}
