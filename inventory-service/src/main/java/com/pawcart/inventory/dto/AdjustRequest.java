package com.pawcart.inventory.dto;

import jakarta.validation.constraints.NotNull;

public record AdjustRequest(@NotNull(message = "delta is required") Integer delta) {
}
