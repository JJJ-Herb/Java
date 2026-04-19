package com.exam.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitAnswerItem {
    @NotNull
    private Long questionId;
    /** JSON array of option ids for objective, plain text for essay */
    private String userChoice;
}
