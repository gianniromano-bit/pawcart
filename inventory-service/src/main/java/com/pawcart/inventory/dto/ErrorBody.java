package com.pawcart.inventory.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

public record ErrorBody(
        LocalDateTime timestamp, int status, String error, String message,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, String> fieldErrors) {
}
