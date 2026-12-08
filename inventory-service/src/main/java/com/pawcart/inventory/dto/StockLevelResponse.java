package com.pawcart.inventory.dto;

import com.pawcart.inventory.model.StockLevel;
import com.pawcart.inventory.model.StockStatus;
import java.time.LocalDateTime;

public record StockLevelResponse(
        Long id, Long itemId, String sku, String itemName,
        Long centreId, String centreName,
        int quantity, int reorderLevel,
        StockStatus status, LocalDateTime lastUpdated) {

    public static StockLevelResponse from(StockLevel s) {
        return new StockLevelResponse(
                s.getId(), s.getItemId(), s.getSku(), s.getItemName(),
                s.getCentre().getId(), s.getCentre().getName(),
                s.getQuantity(), s.getReorderLevel(),
                StockStatus.of(s), s.getLastUpdated());
    }
}
