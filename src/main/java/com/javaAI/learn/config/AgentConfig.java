package com.javaAI.learn.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiStreamingChatModel;
import dev.langchain4j.model.mistralai.MistralAiChatModel;
import dev.langchain4j.model.mistralai.MistralAiEmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;


@Configuration
public class AgentConfig {
		
	@Value("${mistral.api-key}")
	private String mistralApiKey;
	
	@Value("${mistral.chat-model}")
	private String mistralChatModel;
	
	@Value("${mistral.embedding-model}")
	private String mistralEmbeddingModel;
	
	@Value("${gemini.api-key}")
	private String geminiApiKey;
	
	@Value("${gemini.chat-model}")
	private String geminiChatModel;
	
	@Value("${gemini.embedding-model}")
	private String geminiEmbeddingModel;
	
	@Value("${ollama.chat-model}")
	private String ollamaChatModel;
	
	@Value("${ollama.ollama-url}")
	private String ollamaBaseUrl;
	
	
	
	
	@Bean
	public StreamingChatModel streamingChatModel() {
		return GoogleAiGeminiStreamingChatModel.builder()
				.apiKey(geminiApiKey)
				.modelName(geminiChatModel)
				.temperature(0.5)
				.build();
	}
	
	@Bean
	public ChatModel ollamaChatModel() {
		return OllamaChatModel.builder()
				.modelName(ollamaChatModel)
				.baseUrl(ollamaBaseUrl)
				.build();
	}
	
	@Bean
	public ChatModel mistralChatModel() {
		return MistralAiChatModel.builder()
				.apiKey(mistralApiKey)
				.modelName(mistralChatModel)
				.temperature(0.7)
				.sendThinking(true)
				.returnThinking(true)
				.logRequests(true)
				.logResponses(true)
				.build();
	}
	
	@Bean
	public ChatModel geminiChatModel() {
		return GoogleAiGeminiChatModel.builder()
				.apiKey(geminiApiKey)
				.modelName(geminiChatModel)
				.temperature(0.9)
				.sendThinking(true)
				.returnThinking(true)
				.logRequests(true)
				.logResponses(true)
				.build();
	}
	
	@Bean
	public EmbeddingModel mistralEmbeddingModel() {
		return MistralAiEmbeddingModel.builder()
				.apiKey(mistralApiKey)
				.modelName(mistralEmbeddingModel)
				.build();
	}
	
	@Bean 
	public EmbeddingModel geminiEmbeddingModel() {
		return GoogleAiEmbeddingModel.builder()
				.apiKey(geminiApiKey)
				.modelName(geminiEmbeddingModel)
				.build();
	}
	
	@Bean
	public ChatMemoryProvider chatMemoryProvider() {
		return (memoryId) -> MessageWindowChatMemory.withMaxMessages(30);
	}
    
}
