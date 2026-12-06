package org.example.service;

import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;
import java.util.List;

public interface RepairOrderService extends Service<RepairOrder, Integer> {
    RepairOrder createOrder(int deviceId, String problemDescription, String technicianName);
    boolean updateStatus(int orderId, OrderStatus status);
    boolean updateCost(int orderId, double cost);
    boolean assignTechnician(int orderId, String technicianName);
    List<RepairOrder> getOrdersByStatus(OrderStatus status);
    List<RepairOrder> getOrdersByDeviceId(int deviceId);
    String getFullOrderInfo(int orderId);
    boolean deleteOrder(int id);
}
