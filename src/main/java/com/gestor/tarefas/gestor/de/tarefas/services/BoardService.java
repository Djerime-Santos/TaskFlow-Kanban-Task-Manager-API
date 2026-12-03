package com.gestor.tarefas.gestor.de.tarefas.services;

import com.gestor.tarefas.gestor.de.tarefas.exceptions.NotFoundException;
import com.gestor.tarefas.gestor.de.tarefas.model.Board;
import com.gestor.tarefas.gestor.de.tarefas.model.User;
import com.gestor.tarefas.gestor.de.tarefas.repositories.BoardRepository;
import com.gestor.tarefas.gestor.de.tarefas.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public BoardService(BoardRepository boardRepository, UserRepository userRepository, Clock clock) {
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public Board create (String name, Long userId) {
        User user = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new NotFoundException("User not found."));

        Board board = new Board();
        board.setName(name.trim());
        board.setOwner(user);
        board.setCreatedAt(LocalDateTime.now(clock));

        return boardRepository.save(board);
    }

    @Transactional(readOnly = true)
    public List<Board> getBoardsByUser(Long userId) {
        return boardRepository.findByOwnerIdOrderByIdDesc(userId);
    }

    @Transactional(readOnly = true)
    public Board getBoardByIdAndUser(Long id, Long  userId) {
        return boardRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new NotFoundException("Board not found."));
    }

    @Transactional
    public Board renameBoard(Long id, String name, Long userId) {
        Board board = getBoardByIdAndUser(id, userId);

        if (name != null && !name.isBlank()) {
            board.setName(name.trim());
        }
        return boardRepository.save(board);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Board board = getBoardByIdAndUser(id, userId);

        if (board != null) {
            boardRepository.delete(board);
        }
    }
}


































