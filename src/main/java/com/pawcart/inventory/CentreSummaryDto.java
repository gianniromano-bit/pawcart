package com.pawcart.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CentreSummaryDto(
        Long centreId, String centreName,
        int lines, int totalUnits, int lowStockCount, int outOfStockCount) {
}
