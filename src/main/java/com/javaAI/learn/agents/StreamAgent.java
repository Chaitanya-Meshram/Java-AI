package com.javaAI.learn.agents;

import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, streamingChatModel = "streamingChatModel")
public interface StreamAgent {
	TokenStream chat(String message);
}
