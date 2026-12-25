package com.example.ai_assistance.client;

import com.example.ai_assistance.exception.WeatherUnavailableException;
import tools.jackson.databind.JsonNode;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.MediaType;

import java.net.URI;

@Component
public class WttrWeatherClient implements WeatherClient {

    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search";

    private static final String FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast";
    private final RestClient weatherRestClient;

    public WttrWeatherClient(RestClient weatherRestClient) {
        this.weatherRestClient = weatherRestClient;
    }

    @Override
    public String getCurrentWeather(String city) {
        try {
            URI geoUri = UriComponentsBuilder.fromUriString(GEOCODING_URL)
                    .queryParam("name", city)
                    .queryParam("count", 1)
                    .queryParam("language", "en")
                    .queryParam("format", "json")
                    .build()
                    .encode()
                    .toUri();

            JsonNode geo = weatherRestClient.get()
                    .uri(geoUri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

            if (geo == null || !geo.has("results") || geo.get("results").isEmpty()) {
                throw new WeatherUnavailableException("City not found: " + city, null);
            }

            JsonNode location = geo.get("results").get(0);
            double lat = location.get("latitude").asDouble();
            double lon = location.get("longitude").asDouble();
            String resolvedName = location.get("name").asText();

            URI weatherUri = UriComponentsBuilder.fromUriString(FORECAST_URL)
                    .queryParam("latitude", lat)
                    .queryParam("longitude", lon)
                    .queryParam("current", "temperature_2m,relative_humidity_2m,wind_speed_10m")
                    .build()
                    .toUri();

            JsonNode weather = weatherRestClient.get()
                    .uri(weatherUri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

            if (weather == null || !weather.has("current")) {
                throw new WeatherUnavailableException("Weather provider returned an empty response.", null);
            }

            JsonNode current = weather.get("current");
            double temp = current.get("temperature_2m").asDouble();
            int humidity = current.get("relative_humidity_2m").asInt();
            double wind = current.get("wind_speed_10m").asDouble();

            return String.format("%s: %.1f°C, Humidity %d%%, Wind %.1f km/h", resolvedName, temp, humidity, wind);
        } catch (RestClientException exception) {
            throw new WeatherUnavailableException("Could not fetch weather data.", exception);
        }
    }
}
