package com.gestor.tarefas.gestor.de.tarefas.controllers;

import com.gestor.tarefas.gestor.de.tarefas.dtos.TaskRequest;
import com.gestor.tarefas.gestor.de.tarefas.dtos.TaskResponse;
import com.gestor.tarefas.gestor.de.tarefas.dtos.TaskStatusChangeRequest;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskPriority;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import com.gestor.tarefas.gestor.de.tarefas.model.Task;
import com.gestor.tarefas.gestor.de.tarefas.services.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
public class TaskController {
    
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    
    @PostMapping("/boards/{boardId}/tasks")
    public ResponseEntity<TaskResponse> create (@Valid @RequestBody TaskRequest request,
                                                @PathVariable Long boardId,
                                                @AuthenticationPrincipal Long userId) {
        Task task = taskService.create(boardId, userId, request.title(), request.description(), request.status(), request.priority(), request.dueDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.from(task));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> getTaskByIdAndUser(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        Task task = taskService.getTaskByIdAndUser(id, userId);
        return ResponseEntity.ok(TaskResponse.from(task));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> update (@Valid @RequestBody TaskRequest req,
                                                @PathVariable Long id,
                                                @AuthenticationPrincipal Long userId) {
        Task task = taskService.update(id, userId, req.title(), req.description(), req.priority(), req.dueDate());
        return ResponseEntity.ok(TaskResponse.from(task));
    }

    @PatchMapping("/tasks/{id}/status")
    public ResponseEntity<TaskResponse> changeStatus (@PathVariable Long id,
                                                      @AuthenticationPrincipal Long userId,
                                                      @RequestBody TaskStatusChangeRequest newStatus) {
        Task task = taskService.changeStatus(id, userId, newStatus.status());
        return ResponseEntity.ok(TaskResponse.from(task));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> delete (@PathVariable Long id, @AuthenticationPrincipal Long userId) {
       taskService.delete(id, userId);
       return ResponseEntity.noContent().build();
    }

    @GetMapping("/boards/{boardId}/tasks")
    public ResponseEntity<Page<TaskResponse>> getTasksByBoard(@PathVariable Long boardId,
                                                              @RequestParam(required = false) TaskStatus status,
                                                              @RequestParam(required = false) TaskPriority priority,
                                                              @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                                                              @AuthenticationPrincipal Long userId) {

        Page<TaskResponse> page = taskService.getAllTasks(boardId, userId, status, priority, pageable)
                .map(TaskResponse::from);
        return ResponseEntity.ok(page);
    }

}
