package com.pawcart.inventory;

/** Body of POST /api/stock-levels. */
public record StockLevelRequestDto(
        Long itemId, String sku, String itemName,
        Long centreId, Integer quantity, Integer reorderLevel) {
}
