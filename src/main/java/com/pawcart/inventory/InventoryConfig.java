package com.pawcart.inventory;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/** RestTemplate used to call the Inventory microservice. Timeouts keep PawCart responsive if it is down. */
@Configuration
public class InventoryConfig {

    @Bean
    RestTemplate inventoryRestTemplate(RestTemplateBuilder builder,
                                       @Value("${inventory.base-url}") String baseUrl,
                                       @Value("${inventory.timeout-ms:2000}") long timeoutMs) {
        return builder
                .rootUri(baseUrl)
                .setConnectTimeout(Duration.ofMillis(timeoutMs))
                .setReadTimeout(Duration.ofMillis(timeoutMs))
                .build();
    }
}
