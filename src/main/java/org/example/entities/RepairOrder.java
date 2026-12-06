package org.example.entities;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RepairOrder {
    private int id;
    private int deviceId;
    private String problemDescription;
    private OrderStatus status;
    private double cost;
    private String technicianName;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public RepairOrder() {
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.NEW;
    }

    public RepairOrder(int id, int deviceId, String problemDescription, OrderStatus status,
                       double cost, String technicianName) {
        this.id = id;
        this.deviceId = deviceId;
        this.problemDescription = problemDescription;
        this.status = status;
        this.cost = cost;
        this.technicianName = technicianName;
        this.createdAt = LocalDateTime.now();
    }

    public RepairOrder(int deviceId, String problemDescription, String technicianName) {
        this.deviceId = deviceId;
        this.problemDescription = problemDescription;
        this.technicianName = technicianName;
        this.status = OrderStatus.NEW;
        this.cost = 0.0;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        this.deviceId = deviceId;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        String createdStr = createdAt != null ? createdAt.format(FORMATTER) : "N/A";
        String completedStr = completedAt != null ? completedAt.format(FORMATTER) : "-";
        return String.format("RepairOrder [ID=%d, ДевайсID=%d, Описание='%s', Статус=%s, Стоимость=%.2f руб., Мастер='%s', Создан=%s, Завершен=%s]",
                id, deviceId, problemDescription, status != null ? status.getTitle() : "N/A", cost, technicianName, createdStr, completedStr);
    }
}
