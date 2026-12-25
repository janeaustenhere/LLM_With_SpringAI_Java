package com.example.ai_assistance.tools;

import com.example.ai_assistance.config.AssistantProperties;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class UserCityTools {

    private final AssistantProperties properties;

    public UserCityTools(AssistantProperties properties) {
        this.properties = properties;
    }

    @Tool(
            name = "get_user_city",
            description = """
                    Get the user's default city.
                    Use this when the user asks for weather
                    without specifying a city.
                    """
    )
    public String getUserCity() {
        return properties.defaultCity();
    }
}