package com.example.ai_assistance.service;

import com.example.ai_assistance.config.AssistantProperties;
import com.example.ai_assistance.exception.ToolLimitExceededException;
import com.example.ai_assistance.memory.ConversationStore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;

@Service
public class AssistantService {

    private static final Logger log =
            LoggerFactory.getLogger(AssistantService.class);

    private static final String SYSTEM_PROMPT = """
            You are a helpful assistant.
            Always reply in English and within 25 words.

            Use the available tools when necessary.

            For weather requests without a city,
            call get_user_city before get_weather.

            Never invent current weather or time.
            Explain when a tool fails.
            """;

    private final ChatModel chatModel;

    private final ToolCallingManager toolCallingManager;

    private final ConversationStore conversationStore;

    private final AssistantProperties properties;

    private final ChatOptions chatOptions;

    public AssistantService(
            @Qualifier("ollamaChatModel") ChatModel chatModel,
            ToolCallingManager toolCallingManager,
            ConversationStore conversationStore,
            AssistantProperties properties,
            ToolCallback[] assistantToolCallbacks,
            @Value("${spring.ai.ollama.chat.model}") String model
    ) {
        this.chatModel = chatModel;
        this.toolCallingManager = toolCallingManager;
        this.conversationStore = conversationStore;
        this.properties = properties;

        this.chatOptions = OllamaChatOptions.builder()
                .model(model)
                .toolCallbacks(assistantToolCallbacks)
                .build();
    }

    public String chat(
            UUID conversationId,
            String userInput
    ) {

        List<Message> history = new ArrayList<>(
                conversationStore.getHistory(conversationId)
        );

        UserMessage userMessage = new UserMessage(userInput);

        List<Message> promptMessages = new ArrayList<>();

        promptMessages.add(new SystemMessage(SYSTEM_PROMPT));
        promptMessages.addAll(history);
        promptMessages.add(userMessage);

        Prompt prompt = new Prompt(
                promptMessages,
                chatOptions
        );

        ChatResponse response = chatModel.call(prompt);

        int toolRounds = 0;

        while (response.hasToolCalls()) {

            if (toolRounds >= properties.maxToolRounds()) {

                throw new ToolLimitExceededException(
                        properties.maxToolRounds()
                );
            }

            toolRounds++;

            log.info(
                    "Executing tool round {} for conversation {}",
                    toolRounds,
                    conversationId
            );

            ToolExecutionResult result =
                    toolCallingManager.executeToolCalls(
                            prompt,
                            response
                    );

            prompt = new Prompt(
                    result.conversationHistory(),
                    chatOptions
            );

            response = chatModel.call(prompt);
        }

        if (response.getResult() == null ||
                response.getResult().getOutput() == null) {

            throw new IllegalStateException(
                    "The AI model returned an empty response."
            );
        }

        String answer = response.getResult()
                .getOutput()
                .getText();

        if (answer == null || answer.isBlank()) {

            throw new IllegalStateException(
                    "The AI model returned an empty response."
            );
        }

        history.add(userMessage);
        history.add(new AssistantMessage(answer));

        conversationStore.saveHistory(
                conversationId,
                history
        );

        return answer;
    }
}