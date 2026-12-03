package com.gestor.tarefas.gestor.de.tarefas.controllers;

import com.gestor.tarefas.gestor.de.tarefas.dtos.UserResponse;
import com.gestor.tarefas.gestor.de.tarefas.services.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
public class AdminController {

    public final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.listUsers());
    }

}
