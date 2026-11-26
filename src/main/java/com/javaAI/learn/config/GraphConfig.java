package com.javaAI.learn.config;

import java.util.Map;
import java.util.Optional;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.state.AgentState;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;

@Configuration
public class GraphConfig {
	
	public static class AIState extends AgentState {
		public AIState(Map<String, Object> initData) {
			super(initData);
		}
		
		public String query() {
			return value("query", "No query provided");
		}
		
		public int i() {
			return value("i", 0);
		}
		
		public Optional<String> msg1() {
			return value("msg1");
		}
		
		public Optional<String> msg2() {
			return value("msg2");
		}
	}
	
	private Map<String, Object> toUPPERCase(AIState state) {
		String query = state.query();
		return Map.of("msg1", query.toUpperCase());
	}
	private Map<String, Object> surround(AIState state, String charz) {
		String msg = state.msg1().orElseThrow();
		return Map.of("msg2", charz+msg+charz);
	}
	private String conditionToSurround(AIState state) {
		int num = state.i();
		return num%2==0 ? "star":"plus";
	}
	
	@Bean("conditional-graph")
	public CompiledGraph<AIState> createConditionalGraph() throws GraphStateException {
		return new StateGraph<>(AIState::new)
				.addEdge(StateGraph.START, "node_1")
				.addNode("node_1", node_async(this::toUPPERCase))
				.addNode("node_2", node_async(state -> this.surround(state, "*")))
				.addNode("node_3", node_async(state -> this.surround(state, "+")))
				.addConditionalEdges("node_1", edge_async(this::conditionToSurround), Map.of("star","node_2", "plus","node_3"))
				.addEdge("node_2", StateGraph.END)
				.addEdge("node_3", StateGraph.END)
				.compile();
	}
	
	@Bean
	public CompiledGraph<AIState> destroyConditionalGraph() throws GraphStateException {
		return new StateGraph<>(AIState::new)
				.addEdge(StateGraph.START, "node_1")
				.addNode("node_1", node_async(this::toUPPERCase))
				.addNode("node_2", node_async(state -> this.surround(state, "*")))
				.addNode("node_3", node_async(state -> this.surround(state, "+")))
				.addConditionalEdges("node_1", edge_async(this::conditionToSurround), Map.of("star","node_2", "plus","node_3"))
				.addEdge("node_2", StateGraph.END)
				.addEdge("node_3", StateGraph.END)
				.compile();
	}
}
