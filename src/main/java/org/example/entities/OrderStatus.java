package org.example.entities;

public enum OrderStatus {
    NEW("Новый"),
    IN_PROGRESS("В работе"),
    WAITING_PARTS("Ожидает запчастей"),
    READY("Готов к выдаче"),
    COMPLETED("Выдан / Завершен"),
    CANCELLED("Отменен");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return name() + " (" + title + ")";
    }
}
