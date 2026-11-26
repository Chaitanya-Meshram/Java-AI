package com.javaAI.learn.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Inventory {
	@Id
	private Long productId;
	
}
