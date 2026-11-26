package com.javaAI.learn.controller;

//import java.awt.PageAttributes.MediaType;
import org.springframework.http.MediaType;

import java.awt.Taskbar.State;
import java.io.IOException;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bsc.langgraph4j.CompiledGraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.javaAI.learn.agents.AnalyzerAgent;
import com.javaAI.learn.agents.JavaAIAgent;
import com.javaAI.learn.agents.McpAgent;
import com.javaAI.learn.agents.OrderAIAgent;
import com.javaAI.learn.agents.RagAgent;
import com.javaAI.learn.agents.StreamAgent;
import com.javaAI.learn.config.GraphConfig;
import com.javaAI.learn.config.GraphConfig.AIState;
import com.javaAI.learn.dto.AskRequest;
import com.javaAI.learn.dto.AskResponse;
import com.javaAI.learn.dto.ChatHistory;
import com.javaAI.learn.dto.ChatRequest;
import com.javaAI.learn.dto.ChatResp;
import com.javaAI.learn.dto.Course;
import com.javaAI.learn.feign.FeignConfigService;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.service.TokenStream;
import org.springframework.beans.factory.annotation.Qualifier;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/ai")
public class JavaAIController {
	private final JavaAIAgent javaAgent;
	private final OrderAIAgent orderAgent;
	private final RagAgent ragAgent;
	private final McpAgent mcpAgent;
	private final AnalyzerAgent analyzerAgent;
	private final StreamAgent streamAgent;
	private final FeignConfigService feignConfigService;
	
	@Autowired
	@Qualifier("conditional-graph")
	private CompiledGraph<AIState> compiledAIGraph;
	
	
	public JavaAIController(JavaAIAgent javaAgent, OrderAIAgent orderAgent, RagAgent ragAgent, FeignConfigService feignConfigService, 
			McpAgent mcpAgent, AnalyzerAgent analyzerAgent, StreamAgent streamAgent) {
		this.javaAgent = javaAgent;
		this.orderAgent = orderAgent;
		this.ragAgent = ragAgent;
		this.feignConfigService = feignConfigService;
		this.mcpAgent = mcpAgent;
		this.analyzerAgent = analyzerAgent;
		this.streamAgent = streamAgent;
//		this.compiledAIGraph = compiledAIGraph;
	}
	
	
//	AI api calls
	
	@PostMapping("/conditional")
	public String conditionalGraph(@RequestParam String content, @RequestParam int i) {
		final Optional<AIState> optionalState = compiledAIGraph.invoke(Map.of("query", content, "i", i));
		final AIState state = optionalState.get();
		
		IO.println(state.msg1());
		IO.println(state.msg2());
		
		return state.msg2().orElseThrow();
	}
	
	@PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<ChatResp> streamChat(@RequestBody ChatRequest request) {
//		TokenStream stream = streamAgent.chat(request.getMessage());
//		StringBuilder fullResponse = new StringBuilder();
//		CompletableFuture<String> future = new CompletableFuture<>();
//		stream.onCompleteResponse(chatResponse -> {
//			future.complete(fullResponse.toString());
//			IO.print(chatResponse);
//		})
//		.onPartialResponse(token -> {
//			fullResponse.append(token);
//			IO.print(token);
//		})
//		.onError(future::completeExceptionally)
//		.start();
//		return future.join();
		
		return Flux.create(sink -> {
			TokenStream stream = streamAgent.chat(request.getMessage());
			
			stream.onPartialResponse(token -> {
				sink.next(new ChatResp(token));
				IO.print(token);
			})
				.onCompleteResponse(response -> {
					sink.next(new ChatResp(""));
					sink.complete();
					IO.print(response);
				})
				.onError(error -> sink.error(error))
				.start();
		});
		
	}
	
	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public String analyzeImage(@RequestParam("file") MultipartFile file, @RequestParam String userId, @RequestParam String message) {
		if(file.isEmpty()) {
			return "Please upload an image file.";
		}
		
		String base64Image = null;
		try {
			base64Image = Base64.getEncoder().encodeToString(file.getBytes());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			return "Failed to read image: " + e.getMessage();
		}
		String mimeType = file.getContentType() != null ? file.getContentType(): "image/jpeg";
		
		UserMessage userMessage = UserMessage.from(
				TextContent.from(message),
				ImageContent.from(base64Image,mimeType)
			);
		String jsonString = ChatMessageSerializer.messageToJson(userMessage);
		
		return analyzerAgent.chat(userId,jsonString);
	}
	
	@PostMapping("/ask")
	public AskResponse ask(@RequestBody AskRequest request) {
		String response = mcpAgent.ask(request.userId(), request.message());
		return new AskResponse(response);
	}
	
	@GetMapping("/order")
	public String orderSupport(@RequestParam String message) {
		return orderAgent.chat(message);
	}
	
	@PostMapping("/ragParam")
	public String ragParamSupport(@RequestParam String userId, @RequestParam String message) {
		return ragAgent.chat(userId, message);
	}
	
	
//	@GetMapping("/ai")
//	public String aiSupport(@RequestParam String message) {
//		return javaAgent.chat(message);
//	}
	
	@PostMapping("/chat")
	public ResponseEntity<ChatResp> chatSupport(@RequestBody ChatRequest request) {
		String result = javaAgent.chat(request.getUserId(), request.getMessage());
		return ResponseEntity.ok(new ChatResp(result));
	}
	
	@PostMapping("/ragBody")
	public String ragBodySupport(@RequestBody ChatRequest request) {
		return ragAgent.chat(request.getUserId(), request.getMessage());
	}
	
	
	@GetMapping("/chat-history/{userId}")
    public List<ChatHistory> getChatHistory(@PathVariable String userId) {
//		ChatMemory chatMemory;
        ChatMemory chatMemory = ragAgent.getChatMemory(userId);
        ChatMemory javaMemory = javaAgent.getChatMemory(userId);
        
        if(chatMemory == null && javaMemory == null) {
        	return Collections.emptyList();
        }
        else if(chatMemory == null && javaMemory!=null) {
        	chatMemory = javaMemory;
        }
        else if(chatMemory!=null && javaMemory!=null) {
            javaMemory.messages().stream().forEach(chatMemory::add);
        }
        
        return chatMemory.messages().stream()
        		.filter(message -> message instanceof UserMessage || 
        				message instanceof AiMessage || 
        				message instanceof ToolExecutionResultMessage)
        		.map(message -> {
        			if(message instanceof UserMessage userMessage) {
        				return new ChatHistory(userId, userMessage.singleText());
        			}
        			if(message instanceof ToolExecutionResultMessage toolExecutionResultMessage) {
        				return new ChatHistory("Tool", toolExecutionResultMessage.toolName());
        			}
        			AiMessage aiMessage = (AiMessage) message;
        			return new ChatHistory("AI", aiMessage.text());
        			
        		}).toList();
    }
}
