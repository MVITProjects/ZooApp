package com.zooapp.todo.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(@NotBlank @Size(max = 255) String name) {
}
