package com.javaAI.learn.agents;

import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface RefundAgent {
	String checkRefund();
}
