package com.example.ai_assistance.config;

import com.example.ai_assistance.tools.DateTimeTools;
import com.example.ai_assistance.tools.UserCityTools;
import com.example.ai_assistance.tools.WeatherTools;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolConfig {

    @Bean
    public ToolCallback[] assistantToolCallbacks(
            DateTimeTools dateTimeTools,
            WeatherTools weatherTools,
            UserCityTools userCityTools
    ) {

        return ToolCallbacks.from(
                dateTimeTools,
                weatherTools,
                userCityTools
        );
    }

    @Bean
    public ToolCallingManager toolCallingManager() {

        return ToolCallingManager.builder()
                .build();
    }
}