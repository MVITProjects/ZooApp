package com.zooapp.continent.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContinentRequest(@NotBlank @Size(max = 20) String name) {
}
