package com.pawcart.inventory.dto;

import jakarta.validation.constraints.NotBlank;

public record CentreRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "city is required") String city,
        String province) {
}
