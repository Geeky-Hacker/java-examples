package com.geekyhacker.springboot.upgrade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.web.client.RestClient;

@SpringBootTest
class RestClientAutoConfigurationTest {

    @Autowired
    private RestClient.Builder restClientBuilder;

    @Autowired
    private WeatherClient weatherClient;

    @Autowired
    private Environment environment;

    @Test
    void restClientBuilderIsAutoConfigured() {
        assertThat(restClientBuilder).isNotNull();
        assertThat(weatherClient).isNotNull();
    }

    @Test
    void newForwardedHeadersPropertyIsUsed() {
        assertThat(environment.getProperty("server.request.header.forwarded.strategy"))
                .isEqualTo("framework");
        assertThat(environment.getProperty("server.forward-headers-strategy")).isNull();
    }
}
