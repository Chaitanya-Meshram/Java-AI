package com.javaAI.learn.agents;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "ollamaChatModel", chatMemoryProvider = "chatMemoryProvider")
public interface AnalyzerAgent extends ChatMemoryAccess {
	@UserMessage("""
			You are expert in image analysis.
			You can extract text from given image.
			{{message}}
			""")
	String chat(@MemoryId String userId, @V("message") String message);
}
