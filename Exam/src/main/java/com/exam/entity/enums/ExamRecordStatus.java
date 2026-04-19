package com.exam.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExamRecordStatus {
    IN_PROGRESS("IN_PROGRESS"),
    SUBMITTED("SUBMITTED");

    @EnumValue
    @JsonValue
    private final String code;
}
