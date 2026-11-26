package com.javaAI.learn.services;

import java.util.List; 

import org.springframework.stereotype.Service;

import com.javaAI.learn.model.OrderEntity;
import com.javaAI.learn.repository.OrderRepository;


@Service
public class OrderService {
	private final OrderRepository orderRepository;
	
	public OrderService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}
	
	public List<OrderEntity> getAllOrders() {
		return orderRepository.findAllBy()
				.orElseThrow( () -> new RuntimeException("No orders found!") );
	}
	
	public OrderEntity getOrderStatus(String orderId) {
		return orderRepository.findByOrderId(orderId)
				.orElseThrow( () -> new RuntimeException("Order not found: "+orderId) );
	}
	
	public OrderEntity cancelOrder(String orderId) {
		OrderEntity order = orderRepository.findByOrderId(orderId)
				.orElseThrow( () -> new RuntimeException("Order not found: "+orderId) );
		
		if(order.getStatus().equalsIgnoreCase("Shipped")) {
			throw new RuntimeException("Cannot cancel an order that has already been shipped!");
		}
		
		order.setStatus("CANCELLED");
		order.setExpectedDelivery(null);
		return orderRepository.save(order);
	}
	
	public OrderEntity processOrder(String orderId) {
		OrderEntity order = orderRepository.findByOrderId(orderId)
				.orElseThrow( () -> new RuntimeException("Order not found: "+orderId) );
		
		if(order.getStatus().equalsIgnoreCase("Shipped")) {
			throw new RuntimeException("The order is already processed and shipped!");
		} else if(order.getStatus().equalsIgnoreCase("Delivered")) {
			throw new RuntimeException("The order is already processed and delivered!");
		}
		
		order.setStatus("PROCESSING");
		order.setExpectedDelivery("2026-10-07");
		return orderRepository.save(order);
	}
}
