package com.example.ai_assistance.service;

import com.example.ai_assistance.client.WeatherClient;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {

    private final WeatherClient weatherClient;

    public WeatherService(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    public String getCurrentWeather(String city) {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "City must not be empty."
            );
        }

        String normalizedCity = city.trim();

        if (normalizedCity.length() > 100 ||
                !normalizedCity.matches("[\\p{L}\\p{M} .'-]+")) {

            throw new IllegalArgumentException(
                    "Invalid city name."
            );
        }

        return weatherClient.getCurrentWeather(normalizedCity);
    }
}