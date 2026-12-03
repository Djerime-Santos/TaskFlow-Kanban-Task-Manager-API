package com.gestor.tarefas.gestor.de.tarefas.services;

import com.gestor.tarefas.gestor.de.tarefas.enums.Role;
import com.gestor.tarefas.gestor.de.tarefas.exceptions.ConflictException;
import com.gestor.tarefas.gestor.de.tarefas.exceptions.InvalidCredentialsException;
import com.gestor.tarefas.gestor.de.tarefas.exceptions.NotFoundException;
import com.gestor.tarefas.gestor.de.tarefas.model.User;
import com.gestor.tarefas.gestor.de.tarefas.repositories.UserRepository;
import com.gestor.tarefas.gestor.de.tarefas.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User register(String name, String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)){
            throw new ConflictException("Email already exists");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(Role.USER);

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Email already registered.");
        }
    }

//    Autentica email e password via AuthenticationManager PasswordEncoder (401 se inválidos). Exige
//    user.active == true(403 se conta desativada). Gera JWT contendo userId e role

    public String login (String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        if(!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }
        return jwtService.generateToken(user);
    }
}
