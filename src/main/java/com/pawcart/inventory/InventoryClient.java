package com.pawcart.inventory;

import com.pawcart.model.Item;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Talks to the Inventory microservice (port 8081). Every method can throw RestClientException;
 * callers catch it so PawCart keeps working when the service is down (see {@link #isOffline}).
 */
@Component
public class InventoryClient {

    public static final String OFFLINE_MESSAGE = "Inventory service offline";

    private final RestTemplate rest;
    private final long defaultCentreId;
    private final int defaultQuantity;
    private final int defaultReorderLevel;

    public InventoryClient(RestTemplate inventoryRestTemplate,
                           @Value("${inventory.default-centre-id:1}") long defaultCentreId,
                           @Value("${inventory.default-quantity:0}") int defaultQuantity,
                           @Value("${inventory.default-reorder-level:10}") int defaultReorderLevel) {
        this.rest = inventoryRestTemplate;
        this.defaultCentreId = defaultCentreId;
        this.defaultQuantity = defaultQuantity;
        this.defaultReorderLevel = defaultReorderLevel;
    }

    /** GET /api/stock/summary (optionally for one centre). */
    public StockSummaryDto summary(Long centreId) {
        String url = UriComponentsBuilder.fromPath("/api/stock/summary")
                .queryParamIfPresent("centreId", Optional.ofNullable(centreId))
                .build().toUriString();
        return rest.getForObject(url, StockSummaryDto.class);
    }

    /** GET /api/stock-levels, with optional centre and status (OK, LOW, OUT) filters. */
    public List<StockLevelDto> stockLevels(Long centreId, String status) {
        String url = UriComponentsBuilder.fromPath("/api/stock-levels")
                .queryParamIfPresent("centreId", Optional.ofNullable(centreId))
                .queryParamIfPresent("status", Optional.ofNullable(status))
                .build().toUriString();
        StockLevelDto[] body = rest.getForObject(url, StockLevelDto[].class);
        return body == null ? List.of() : Arrays.asList(body);
    }

    /** POST /api/stock-levels: starting stock line for a newly created item. */
    public void createStock(Item item) {
        StockLevelRequestDto body = new StockLevelRequestDto(
                item.getId(), item.getSku(), item.getName(),
                defaultCentreId, defaultQuantity, defaultReorderLevel);
        rest.postForEntity("/api/stock-levels", body, StockLevelDto.class);
    }

    /** DELETE /api/stock-levels/by-item/{id}: remove all stock for a deleted item. */
    public void deleteStockForItem(Long itemId) {
        rest.delete("/api/stock-levels/by-item/{itemId}", itemId);
    }

    /** True when the service could not be reached or failed (timeout, refused, 5xx). */
    public static boolean isOffline(RestClientException e) {
        return e instanceof ResourceAccessException || e instanceof HttpServerErrorException;
    }

    /** Short message for banners and flash warnings. */
    public static String describe(RestClientException e) {
        if (isOffline(e)) return OFFLINE_MESSAGE;
        if (e instanceof HttpStatusCodeException h) {
            return "Inventory service rejected the request (HTTP " + h.getStatusCode().value() + ")";
        }
        return "Inventory service request failed";
    }
}
