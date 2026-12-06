package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.RepairOrderController;
import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;

public class UpdateOrderStatusCommand implements Command {
    private final RepairOrderController orderController;

    public UpdateOrderStatusCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Изменение статуса заказа ---");
        int orderId = ConsoleHelper.readInt("Введите ID заказа");
        RepairOrder order = orderController.getOrderById(orderId);
        if (order == null) {
            System.out.println("Заказ с ID=" + orderId + " не найден.");
            return;
        }

        System.out.println("Текущий статус заказа: " + order.getStatus().getTitle());
        System.out.println("Выберите новый статус:");
        OrderStatus[] statuses = OrderStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d) %s\n", (i + 1), statuses[i].getTitle());
        }

        int choice = ConsoleHelper.readInt("Номер статуса (1-" + statuses.length + ")");
        if (choice < 1 || choice > statuses.length) {
            System.out.println("Неверный номер статуса.");
            return;
        }

        OrderStatus newStatus = statuses[choice - 1];
        boolean updated = orderController.updateStatus(orderId, newStatus);
        if (updated) {
            System.out.println(" Статус заказа №" + orderId + " изменен на: " + newStatus.getTitle());
        } else {
            System.out.println("Не удалось обновить статус.");
        }
    }

    @Override
    public String getCommandName() {
        return "Изменить статус заказа";
    }
}
