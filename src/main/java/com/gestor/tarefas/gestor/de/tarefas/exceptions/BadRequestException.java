package com.gestor.tarefas.gestor.de.tarefas.exceptions;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
