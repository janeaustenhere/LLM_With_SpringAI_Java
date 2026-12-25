package com.example.ai_assistance.memory;

import com.example.ai_assistance.config.AssistantProperties;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class ConversationStore {

    private final Map<UUID, List<Message>> conversations =
            new LinkedHashMap<>(16, 0.75f, true);

    private final int maxConversations;
    private final int maxMessages;

    public ConversationStore(AssistantProperties properties) {

        this.maxConversations = properties.maxConversations();
        this.maxMessages = Math.multiplyExact(
                properties.maxTurns(),
                2
        );
    }

    public synchronized List<Message> getHistory(
            UUID conversationId
    ) {

        return new ArrayList<>(
                conversations.getOrDefault(
                        conversationId,
                        List.of()
                )
        );
    }

    public synchronized void saveHistory(
            UUID conversationId,
            List<Message> messages
    ) {

        int start = Math.max(
                0,
                messages.size() - maxMessages
        );

        List<Message> trimmed = new ArrayList<>(
                messages.subList(start, messages.size())
        );

        conversations.put(conversationId, trimmed);

        while (conversations.size() > maxConversations) {

            UUID oldestId =
                    conversations.keySet()
                            .iterator()
                            .next();

            conversations.remove(oldestId);
        }
    }

    public synchronized void clear(UUID conversationId) {

        conversations.remove(conversationId);
    }
}