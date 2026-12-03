package com.gestor.tarefas.gestor.de.tarefas.dtos;

import com.gestor.tarefas.gestor.de.tarefas.enums.TaskPriority;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import com.gestor.tarefas.gestor.de.tarefas.model.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long BoardId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getBoard().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
