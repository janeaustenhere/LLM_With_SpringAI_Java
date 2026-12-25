package com.example.ai_assistance.models;

import java.util.UUID;

public record ChatResponseDto(

        UUID conversationId,

        String answer

) {
}