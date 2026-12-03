package com.gestor.tarefas.gestor.de.tarefas.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record BoardRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 150 characters")
        String name
) {
}
