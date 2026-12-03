package com.gestor.tarefas.gestor.de.tarefas.dtos;

import com.gestor.tarefas.gestor.de.tarefas.enums.Role;
import com.gestor.tarefas.gestor.de.tarefas.model.User;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        LocalDateTime createdAt
) {

    public static UserResponse from (User user){
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );

    }
}
