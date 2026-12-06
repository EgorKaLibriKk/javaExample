package org.example.controller;

import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;
import org.example.service.RepairOrderService;
import org.example.service.RepairOrderServiceImpl;

import java.util.List;

/**
 * Контроллер для взаимодействия с модулем заказов на ремонт.
 */
public class RepairOrderController {
    private final RepairOrderService orderService;

    public RepairOrderController() {
        this.orderService = RepairOrderServiceImpl.getInstance();
    }

    public RepairOrderController(RepairOrderService orderService) {
        this.orderService = orderService;
    }

    public RepairOrder createOrder(int deviceId, String problemDescription, String technicianName) {
        return orderService.createOrder(deviceId, problemDescription, technicianName);
    }

    public List<RepairOrder> getAllOrders() {
        return orderService.getAll();
    }

    public RepairOrder getOrderById(int id) {
        return orderService.getById(id);
    }

    public boolean updateStatus(int orderId, OrderStatus status) {
        return orderService.updateStatus(orderId, status);
    }

    public boolean updateCost(int orderId, double cost) {
        return orderService.updateCost(orderId, cost);
    }

    public boolean assignTechnician(int orderId, String technicianName) {
        return orderService.assignTechnician(orderId, technicianName);
    }

    public List<RepairOrder> getOrdersByStatus(OrderStatus status) {
        return orderService.getOrdersByStatus(status);
    }

    public List<RepairOrder> getOrdersByDeviceId(int deviceId) {
        return orderService.getOrdersByDeviceId(deviceId);
    }

    public String getFullOrderDetails(int orderId) {
        return orderService.getFullOrderInfo(orderId);
    }

    public boolean deleteOrder(int id) {
        return orderService.deleteOrder(id);
    }
}
