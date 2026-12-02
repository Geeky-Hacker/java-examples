package com.geekyhacker.springboot.upgrade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class WeatherClientTest {

    @Test
    void clientReadsReportFromUpstream() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://weather.test/weather/Berlin"))
                .andRespond(withSuccess("{\"city\":\"Berlin\",\"temperature\":7.5}",
                        MediaType.APPLICATION_JSON));

        WeatherClient weatherClient = new WeatherClient(builder, "http://weather.test");

        assertThat(weatherClient.current("Berlin"))
                .isEqualTo(new WeatherReport("Berlin", 7.5));
        server.verify();
    }
}
