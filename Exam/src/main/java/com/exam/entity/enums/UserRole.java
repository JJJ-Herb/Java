package com.exam.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    MANAGER("MANAGER"),
    EMPLOYEE("EMPLOYEE");

    @EnumValue
    @JsonValue
    private final String code;
}
