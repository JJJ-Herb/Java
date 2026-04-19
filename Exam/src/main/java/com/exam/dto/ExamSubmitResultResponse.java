package com.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamSubmitResultResponse {
    private Integer score;
    private Integer passScore;
    private boolean passed;
}
