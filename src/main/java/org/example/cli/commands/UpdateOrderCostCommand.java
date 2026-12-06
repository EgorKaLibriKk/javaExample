package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.RepairOrderController;
import org.example.entities.RepairOrder;

public class UpdateOrderCostCommand implements Command {
    private final RepairOrderController orderController;

    public UpdateOrderCostCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Установка стоимости ремонта ---");
        int orderId = ConsoleHelper.readInt("Введите ID заказа");
        RepairOrder order = orderController.getOrderById(orderId);
        if (order == null) {
            System.out.println("Заказ с ID=" + orderId + " не найден.");
            return;
        }

        System.out.printf("Текущая стоимость заказа №%d: %.2f руб.\n", orderId, order.getCost());
        double cost = ConsoleHelper.readDouble("Введите новую стоимость (руб)");

        try {
            boolean updated = orderController.updateCost(orderId, cost);
            if (updated) {
                System.out.printf(" Стоимость заказа №%d успешно установлена: %.2f руб.\n", orderId, cost);
            } else {
                System.out.println("Не удалось обновить стоимость.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getCommandName() {
        return "Установить стоимость ремонта";
    }
}
