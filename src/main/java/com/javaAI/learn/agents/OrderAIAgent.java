package com.javaAI.learn.agents;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;


@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "geminiChatModel", tools = {"orderTools","weatherTool","fileWriteTool"})
public interface OrderAIAgent {
	@SystemMessage("You are an ecommerce customer support assistant."
			+ "When a customer asks about an order, use the available tools to get real order information."
			+ "Do not invent order status."
			+ "Keep your response concise and helpful.")
	String chat(String message);
}
