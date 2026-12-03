package com.gestor.tarefas.gestor.de.tarefas.services;

import com.gestor.tarefas.gestor.de.tarefas.dtos.TaskResponse;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskPriority;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import com.gestor.tarefas.gestor.de.tarefas.exceptions.NotFoundException;
import com.gestor.tarefas.gestor.de.tarefas.exceptions.UnprocessableEntityException;
import com.gestor.tarefas.gestor.de.tarefas.model.Board;
import com.gestor.tarefas.gestor.de.tarefas.model.Task;
import com.gestor.tarefas.gestor.de.tarefas.repositories.BoardRepository;
import com.gestor.tarefas.gestor.de.tarefas.repositories.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, BoardRepository boardRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.boardRepository = boardRepository;
        this.clock = clock;
    }

    @Transactional
    public Task create(Long boardId, Long userId, String title, String description, TaskStatus status, TaskPriority priority, LocalDate dueDate) {
        Board board = boardRepository.findByIdAndOwnerId(boardId, userId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        LocalDateTime now = LocalDateTime.now(clock);

        Task task = new Task();
        task.setBoard(board);
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public Page<Task> getAllTasks (Long boardId, Long userId, TaskStatus status, TaskPriority priority, Pageable pageable) {
        boardRepository.findByIdAndOwnerId(boardId, userId)
                .orElseThrow(() -> new NotFoundException("Board not found"));

        return taskRepository.findByBoardAndFilters(boardId, userId, status, priority, pageable);
    }

    @Transactional(readOnly = true)
    public Task getTaskByIdAndUser(Long taskId, Long userId) {
        return taskRepository.findByIdAndBoardOwnerId(taskId, userId)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    @Transactional
    public Task update(Long id, Long userId, String title, String description, TaskPriority priority, LocalDate dueDate) {
        Task task = getTaskByIdAndUser(id, userId);

        if (title != null && !title.isBlank()) {
            task.setTitle(title.trim());
        }

        if (description != null && !description.isBlank()) {
            task.setDescription(description.trim());
        }

        if (priority != null) {
            task.setPriority(priority);
        }

        task.setDueDate(dueDate);
        task.setUpdatedAt(LocalDateTime.now(clock));

        return taskRepository.save(task);
    }

    @Transactional
    public void delete(Long id, Long userId){
        Task task = getTaskByIdAndUser(id, userId);
        taskRepository.delete(task);
    }

    @Transactional
    public Task changeStatus (Long id, Long userId, TaskStatus newStatus){
        Task task = getTaskByIdAndUser(id, userId);

        TaskStatus currentStatus = task.getStatus();

        if(newStatus == null || !currentStatus.canTransitionto(newStatus)){
            throw new UnprocessableEntityException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }
        task.setStatus(newStatus);
        task.setUpdatedAt(LocalDateTime.now(clock));

        return taskRepository.save(task);
    }
}
