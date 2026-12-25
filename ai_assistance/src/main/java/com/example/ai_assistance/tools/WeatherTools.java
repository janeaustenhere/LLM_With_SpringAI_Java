package com.example.ai_assistance.tools;

import com.example.ai_assistance.exception.WeatherUnavailableException;
import com.example.ai_assistance.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {

    private static final Logger log =
            LoggerFactory.getLogger(WeatherTools.class);

    private final WeatherService weatherService;

    public WeatherTools(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Tool(
            name = "get_weather",
            description = "Get the current weather for a specified city."


    )
    public String getWeather(

            @ToolParam(
                    description = "Name of the city, such as Mumbai."
            )
            String city

    ) {

        try {

            log.info("Fetching weather for city {}", city);

            return weatherService.getCurrentWeather(city);

        } catch (WeatherUnavailableException exception) {

            log.warn("Weather provider unavailable", exception);

            return "Could not fetch weather data.";

        } catch (IllegalArgumentException exception) {

            return "Please provide a valid city name.";
        }
    }
}