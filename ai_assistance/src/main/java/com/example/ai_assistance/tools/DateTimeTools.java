package com.example.ai_assistance.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeTools {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Clock clock;

    public DateTimeTools(Clock clock) {
        this.clock = clock;
    }

    @Tool(
            name = "get_current_time",
            description = "Get the current date and time in yyyy-MM-dd HH:mm:ss format."
    )
    public String getCurrentTime() {

        return LocalDateTime.now(clock)
                .format(FORMATTER);
    }
}