package com.javaAI.learn.controller;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaAI.learn.dto.Course;
import com.javaAI.learn.feign.FeignConfigService;

@RestController
@RequestMapping("/api")
public class NormalAPIController {
	private final FeignConfigService feignConfigService;
	
	public NormalAPIController(FeignConfigService feignConfigService) {
		this.feignConfigService=feignConfigService;
	}
	
	
//	normal api calls
	
	@GetMapping("service-a/{name}")
	public String getResponse(@PathVariable String name) {
		System.out.println("Inside service-a");
		return feignConfigService.getResponse(name);
	}
	
	@GetMapping("/allCourses")
	public ResponseEntity<List<Course>> getAllCourses() {
		return ResponseEntity.ok(
				Stream.of(
					new Course("C001", "Java Basics", 199.99),
		            new Course("C002", "Spring Boot Mastery", 299.99),
		            new Course("C003", "Angular for Beginners", 249.99),
		            new Course("C004", "Microservices Architecture", 399.99),
		            new Course("C005", "Kubernetes for Developers", 349.99)
				).collect(Collectors.toList())
			);
	}
}
