package com.gestor.tarefas.gestor.de.tarefas.controllers;

import com.gestor.tarefas.gestor.de.tarefas.dtos.BoardRequest;
import com.gestor.tarefas.gestor.de.tarefas.dtos.BoardResponse;
import com.gestor.tarefas.gestor.de.tarefas.model.Board;
import com.gestor.tarefas.gestor.de.tarefas.services.BoardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/boards")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @PostMapping
    public ResponseEntity<BoardResponse> create(@Valid @RequestBody BoardRequest req, @AuthenticationPrincipal Long userId) {
        Board board = boardService.create(req.name(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(BoardResponse.from(board));
    }

    @GetMapping
    public ResponseEntity<List<BoardResponse>> getAll(@AuthenticationPrincipal Long userId) {
        List<BoardResponse> board = boardService.getBoardsByUser(userId).stream()
                .map(board1 -> new BoardResponse(board1.getId(), board1.getName(), board1.getCreatedAt()))
                .toList();
        return ResponseEntity.ok(board);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BoardResponse> getBoardById (@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        Board board = boardService.getBoardByIdAndUser(id, userId);
        return ResponseEntity.ok(BoardResponse.from(board));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BoardResponse> update(@Valid @RequestBody BoardRequest req, @AuthenticationPrincipal Long userId, @PathVariable Long id) {
        Board board = boardService.renameBoard(id, req.name(), userId);
        return ResponseEntity.ok(BoardResponse.from(board));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete (@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        boardService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
