package com.gestor.tarefas.gestor.de.tarefas.dtos;

public record TokenResponse(
        String token,
        String type,
        Long expiresIn

) {
}
