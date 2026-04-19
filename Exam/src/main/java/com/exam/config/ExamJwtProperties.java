package com.exam.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "exam.jwt")
public class ExamJwtProperties {
    private String secret = "ChangeThisToAVeryLongSecretKeyForHS256AlgorithmAtLeast256Bits!!";
    private long expirationMs = 86400000L;
}
