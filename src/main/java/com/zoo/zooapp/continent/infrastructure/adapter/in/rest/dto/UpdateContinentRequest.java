package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateContinentRequest(
        @NotBlank(message = "Continent name must not be blank")
        @Size(max = 20, message = "Continent name must not exceed 20 characters")
        String name
) {
    public UpdateContinentRequest {
        name = name != null ? name.trim() : null;
    }
}
