package com.javaAI.learn.tools;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.javaAI.learn.model.OrderEntity;
import com.javaAI.learn.services.OrderService;

import dev.langchain4j.agent.tool.Tool;

@Component
public class OrderTools {
	private final OrderService orderService;
	
	public OrderTools(OrderService orderService) {
		this.orderService = orderService;
	}
	
	@Tool("Get all orders and their details")
	public List<OrderEntity> getAllOrders() {
		System.out.println("TOOL CALLED -> getAllOrders()");
		return orderService.getAllOrders();
	}
	
	@Tool("Get the current status and delivery information for an order")
	public OrderEntity getOrderStatus(String orderId) {
		System.out.println("TOOL CALLED -> getOrderStatus(" + orderId + ")");
		return orderService.getOrderStatus(orderId);
	}
	
	@Tool("Cancel an order")
	public OrderEntity cancelOrder(String orderId) {
		System.out.println("TOOL CALLED -> cancelOrder(" + orderId + ")");
		return orderService.cancelOrder(orderId);
	}
	
	@Tool("Process an order")
	public OrderEntity processOrder(String orderId) {
		System.out.println("TOOL CALLED -> cancelOrder(" + orderId + ")");
		return orderService.processOrder(orderId);
	}
}
