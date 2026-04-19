package com.exam.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 员工端取卷接口 {@code GET /api/employee/exams/{examId}/paper} 在 {@code Result.data} 中的形态。
 * 题目始终在 {@code questions} 数组中，不会把题目数组作为 {@code data} 根节点返回。
 */
@Data
public class ExamPaperResponse {
    private Long examId;
    private String title;
    private String description;
    private Integer durationMinutes;
    private Integer passScore;
    private Integer totalScore;
    private Long courseId;
    /** 非 null；成功时至少包含一道题（否则服务端业务异常，不会返回 code=0） */
    private List<ExamPaperQuestionView> questions = new ArrayList<>();
}
