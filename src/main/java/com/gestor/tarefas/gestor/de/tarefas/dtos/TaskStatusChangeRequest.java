package com.gestor.tarefas.gestor.de.tarefas.dtos;

import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusChangeRequest(@NotNull(message = "Status is required") TaskStatus status) {
}
