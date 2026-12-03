package com.gestor.tarefas.gestor.de.tarefas.dtos;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull Long status
) {
}
