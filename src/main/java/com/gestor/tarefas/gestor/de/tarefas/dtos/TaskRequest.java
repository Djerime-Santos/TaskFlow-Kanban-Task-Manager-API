package com.gestor.tarefas.gestor.de.tarefas.dtos;

import com.gestor.tarefas.gestor.de.tarefas.enums.TaskPriority;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(

        @NotBlank
        @Size(max = 100, message = "Title must be at most 100 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate
) {
}
