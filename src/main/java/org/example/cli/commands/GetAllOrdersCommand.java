package org.example.cli.commands;

import org.example.cli.Command;
import org.example.controller.RepairOrderController;
import org.example.entities.RepairOrder;

import java.util.List;

public class GetAllOrdersCommand implements Command {
    private final RepairOrderController orderController;

    public GetAllOrdersCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Список всех заказов на ремонт ---");
        List<RepairOrder> orders = orderController.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("Заказов на ремонт пока нет.");
            return;
        }
        for (RepairOrder o : orders) {
            System.out.println(o);
        }
    }

    @Override
    public String getCommandName() {
        return "Показать все заказы";
    }
}
