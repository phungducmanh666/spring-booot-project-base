package com.datn.servicesv2.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Example Feign Client for calling other microservices
 * Replace "other-service" with the actual service name registered in Eureka
 */
@FeignClient(name = "other-service")
public interface OtherServiceClient {

    @GetMapping("/api/example/{id}")
    String getExampleData(@PathVariable("id") Long id);
}
