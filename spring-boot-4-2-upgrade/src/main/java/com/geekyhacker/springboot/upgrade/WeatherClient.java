package com.geekyhacker.springboot.upgrade;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WeatherClient {

    private final RestClient client;

    public WeatherClient(RestClient.Builder builder,
                         @Value("${weather.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public WeatherReport current(String city) {
        return client.get()
                .uri("/weather/{city}", city)
                .retrieve()
                .body(WeatherReport.class);
    }
}
