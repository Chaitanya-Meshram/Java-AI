package com.javaAI.learn.agents;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "ollamaChatModel", toolProvider = "mcpToolProvider", chatMemoryProvider = "chatMemoryProvider")
public interface McpAgent extends ChatMemoryAccess {
	@SystemMessage("""
			You are expert math assistant and your task is to answer user query and use math tool for accurate calculation.
			""")
	String ask(@MemoryId String memoryId, @UserMessage String message);
}
