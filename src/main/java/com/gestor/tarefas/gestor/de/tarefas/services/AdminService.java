package com.gestor.tarefas.gestor.de.tarefas.services;

import com.gestor.tarefas.gestor.de.tarefas.dtos.UserResponse;
import com.gestor.tarefas.gestor.de.tarefas.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }
}
