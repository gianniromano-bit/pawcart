package com.pawcart.inventory.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/ping")
    Map<String, String> ping() {
        return Map.of("status", "UP", "service", "inventory-service");
    }
}
