package com.javaAI.learn.agents;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;


@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "mistralChatModel", chatMemoryProvider = "chatMemoryProvider", contentRetriever = "contentRetriever")
public interface RagAgent extends ChatMemoryAccess {
	@SystemMessage("""
		    You are a helpful assistant. You can:
		    - Get current weather for any city
		    - Perform calculations
		    - Lookup for product information
		    Always be concise and helpful
		        Rules:
		        - Answer the user's question accurately and concisely.
		        - Use the appropriate tool whenever the required information is available through a tool.
		        - Do not guess or fabricate information.
		        - If you don't know the answer and no available tool can provide the information, politely say "I cannot help you!"
		        - If a tool does not return relevant information, do not make up an answer. Politely say that you cannot process the request.
		    """)
	String chat(@MemoryId String userId, @UserMessage String userMessage);
}
