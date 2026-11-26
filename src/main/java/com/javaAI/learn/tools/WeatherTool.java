package com.javaAI.learn.tools;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import dev.langchain4j.agent.tool.Tool;

@Component
public class WeatherTool {
	@Tool("Get current weather for any given city")
	public String getWeather(String city) {
		return String.format("Weather for city %s is 32 degree celcius", city);
	}
}
