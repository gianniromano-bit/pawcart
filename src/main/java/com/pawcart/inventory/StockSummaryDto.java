package com.pawcart.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;

/** Response of GET /api/stock/summary. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record StockSummaryDto(
        LocalDateTime generatedAt,
        int totalUnits, int totalLines,
        int lowStockCount, int outOfStockCount,
        List<CentreSummaryDto> byCentre,
        List<StockLevelDto> lowStockItems) {
}
