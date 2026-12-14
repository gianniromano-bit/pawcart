package com.pawcart.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/** One stock line as returned by the Inventory service (status is OK, LOW or OUT). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record StockLevelDto(
        Long id, Long itemId, String sku, String itemName,
        Long centreId, String centreName,
        int quantity, int reorderLevel,
        String status, LocalDateTime lastUpdated) {
}
