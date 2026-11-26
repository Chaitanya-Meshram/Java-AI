package com.javaAI.learn.agents;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "geminiChatModel", chatMemoryProvider = "chatMemoryProvider")
public interface JavaAIAgent extends ChatMemoryAccess {
	String chat(@MemoryId String userId, @UserMessage String message);
}
