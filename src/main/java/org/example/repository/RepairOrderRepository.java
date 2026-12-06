package org.example.repository;

import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;
import java.util.List;

public interface RepairOrderRepository extends Repository<RepairOrder, Integer> {
    List<RepairOrder> getByStatus(OrderStatus status);
    List<RepairOrder> getByDeviceId(int deviceId);
}
