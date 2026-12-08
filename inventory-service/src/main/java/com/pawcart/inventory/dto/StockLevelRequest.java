package com.pawcart.inventory.dto;

import jakarta.validation.constraints.*;

public record StockLevelRequest(
        @NotNull(message = "itemId is required") Long itemId,
        @NotBlank(message = "sku is required") String sku,
        @NotBlank(message = "itemName is required") String itemName,
        @NotNull(message = "centreId is required") Long centreId,
        @NotNull(message = "quantity is required") @Min(value = 0, message = "must be 0 or more") Integer quantity,
        @NotNull(message = "reorderLevel is required") @Min(value = 0, message = "must be 0 or more") Integer reorderLevel) {
}
