package com.gestor.tarefas.gestor.de.tarefas.dtos;

import com.gestor.tarefas.gestor.de.tarefas.model.Board;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record BoardResponse(
        Long id,
        String name,
        LocalDateTime createdAt) {

    public static BoardResponse from (Board board) {
        return new BoardResponse(
                board.getId(),
                board.getName(),
                board.getCreatedAt()
        );
    }
}
