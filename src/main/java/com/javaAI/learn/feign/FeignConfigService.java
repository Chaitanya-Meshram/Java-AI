package com.javaAI.learn.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "blog-service", path = "/api")
public interface FeignConfigService {
	
	@GetMapping("service-c/{name}")
	public String getResponse(@PathVariable String name);
}
