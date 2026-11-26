package com.javaAI.learn.config;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;

@Configuration
public class McpClientConfig {
	
	@Value("${ollama.github-token}")
	private String githubToken;
	
	@Value("${ollama.hftoken}")
	private String hfToken;
	
	@Bean
	public McpToolProvider mcpToolProvider() {
		McpTransport transport = new StreamableHttpMcpTransport.Builder()
				.url("http://localhost:8000/mcp")
//				.customHeaders(Map.of("Authorization", "Bearer " + githubToken))
				.logRequests(true)
				.logResponses(true)
				.build();
		
		McpClient client = new DefaultMcpClient.Builder()
				.key("LeaveMCPClient")
				.transport(transport)
//				.protocolVersion("2026-07-28")
				.build();
		
		return McpToolProvider.builder()
				.mcpClients(client)
				.build();
	}
}
