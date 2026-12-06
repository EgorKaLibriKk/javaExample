package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.RepairOrderController;
import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;

import java.util.List;

public class FilterOrdersByStatusCommand implements Command {
    private final RepairOrderController orderController;

    public FilterOrdersByStatusCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Фильтрация заказов по статусу ---");
        OrderStatus[] statuses = OrderStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d) %s\n", (i + 1), statuses[i].getTitle());
        }

        int choice = ConsoleHelper.readInt("Выберите статус (1-" + statuses.length + ")");
        if (choice < 1 || choice > statuses.length) {
            System.out.println("Неверный номер статуса.");
            return;
        }

        OrderStatus selected = statuses[choice - 1];
        List<RepairOrder> filtered = orderController.getOrdersByStatus(selected);
        if (filtered.isEmpty()) {
            System.out.println("Заказов со статусом '" + selected.getTitle() + "' не найдено.");
            return;
        }

        System.out.println("Заказы со статусом '" + selected.getTitle() + "':");
        for (RepairOrder o : filtered) {
            System.out.println(o);
        }
    }

    @Override
    public String getCommandName() {
        return "Фильтр заказов по статусу";
    }
}
