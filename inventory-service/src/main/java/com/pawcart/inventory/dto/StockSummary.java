package com.pawcart.inventory.dto;

import java.time.LocalDateTime;
import java.util.List;

public record StockSummary(
        LocalDateTime generatedAt,
        int totalUnits, int totalLines,
        int lowStockCount, int outOfStockCount,
        List<CentreSummary> byCentre,
        List<StockLevelResponse> lowStockItems) {
}
