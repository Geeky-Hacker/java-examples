package com.geekyhacker.springaiagent;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class WeatherTools {

    public final AtomicInteger invocations = new AtomicInteger();

    @Tool(description = "Get weather information")
    public String getWeather(@ToolParam(description = "name of a city") String city) {
        invocations.incrementAndGet();
        return "Rain expected in " + city;
    }
}
