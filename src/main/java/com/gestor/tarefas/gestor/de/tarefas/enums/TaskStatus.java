package com.gestor.tarefas.gestor.de.tarefas.enums;

public enum TaskStatus {
    TODO,
    DOING,
    DONE;

    public boolean canTransitionto(TaskStatus nextStatus) {
        if (this == nextStatus) {
            return false;
        }
        return switch (this) {
            case TODO -> nextStatus == DOING;
            case DOING -> nextStatus == DONE || nextStatus == TODO;
            case DONE -> nextStatus == DOING;
        };
    }
}
