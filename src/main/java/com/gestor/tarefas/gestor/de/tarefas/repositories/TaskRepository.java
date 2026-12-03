package com.gestor.tarefas.gestor.de.tarefas.repositories;

import com.gestor.tarefas.gestor.de.tarefas.enums.TaskPriority;
import com.gestor.tarefas.gestor.de.tarefas.enums.TaskStatus;
import com.gestor.tarefas.gestor.de.tarefas.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t JOIN t.board b WHERE t.id = :taskId AND b.owner.id = :userId")
    Optional<Task> findByIdAndBoardOwnerId(@Param("taskId") Long taskId, @Param("userId")Long userId);

    @Query("SELECT t FROM Task t JOIN t.board b WHERE b.id = :boardId AND b.owner.id = :userId " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:priority IS NULL OR t.priority = :priority)")
    Page<Task> findByBoardAndFilters(
            @Param("boardId") Long boardId,
            @Param("userId") Long userId,
            @Param("status")TaskStatus status,
            @Param("priority")TaskPriority priority,
            Pageable pageable
            );
}
