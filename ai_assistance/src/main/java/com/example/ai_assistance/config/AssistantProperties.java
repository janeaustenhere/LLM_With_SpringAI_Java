package com.example.ai_assistance.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "assistant")
public record AssistantProperties(

        @Min(1)
        int maxToolRounds,

        @Min(1)
        int maxConversations,

        @Min(1)
        int maxTurns,

        @NotBlank
        String defaultCity,

        @NotBlank
        String zoneId

) {
}