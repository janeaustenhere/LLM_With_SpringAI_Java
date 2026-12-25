package com.example.ai_assistance.exception;

public class WeatherUnavailableException
        extends RuntimeException {

    public WeatherUnavailableException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}