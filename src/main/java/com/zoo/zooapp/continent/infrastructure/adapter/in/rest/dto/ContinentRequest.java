package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Boundary validation mirrors {@code continent.continent_name VARCHAR(20) NOT NULL}.
 * The pattern limits the trimmed length to 20, since the domain trims the name.
 */
public record ContinentRequest(
        @NotBlank(message = "name must not be blank")
        @Pattern(regexp = "^\\s*\\S(?:.{0,18}\\S)?\\s*$",
                message = "name must be at most 20 characters")
        String name) {}
