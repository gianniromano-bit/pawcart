package com.pawcart.inventory.dto;

public record CentreSummary(
        Long centreId, String centreName,
        int lines, int totalUnits, int lowStockCount, int outOfStockCount) {
}
