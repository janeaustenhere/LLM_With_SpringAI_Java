package com.example.ai_assistance.controller;

import com.example.ai_assistance.memory.ConversationStore;
import com.example.ai_assistance.models.ChatResponseDto;
import com.example.ai_assistance.models.ChatRequest;
import com.example.ai_assistance.service.AssistantService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    private final ConversationStore conversationStore;

    public AssistantController(
            AssistantService assistantService,
            ConversationStore conversationStore
    ) {

        this.assistantService = assistantService;
        this.conversationStore = conversationStore;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponseDto> chat(

            @Valid
            @RequestBody
            ChatRequest request

    ) {

        String answer = assistantService.chat(
                request.conversationId(),
                request.message()
        );

        ChatResponseDto response =
                new ChatResponseDto(
                        request.conversationId(),
                        answer
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<Void> clearConversation(

            @PathVariable
            UUID conversationId

    ) {

        conversationStore.clear(conversationId);

        return ResponseEntity.noContent().build();
    }
}