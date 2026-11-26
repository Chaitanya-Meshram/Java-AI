package com.javaAI.learn.repository;

import java.util.List; 
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.javaAI.learn.model.OrderEntity;


@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
	Optional<OrderEntity> findByOrderId(String orderId);
	
	Optional<List<OrderEntity>> findAllBy();
}


