package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.RepairOrderController;

public class GetOrderDetailsCommand implements Command {
    private final RepairOrderController orderController;

    public GetOrderDetailsCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Просмотр детального заказ-наряда ---");
        int orderId = ConsoleHelper.readInt("Введите номер (ID) заказа");
        String details = orderController.getFullOrderDetails(orderId);
        System.out.println(details);
    }

    @Override
    public String getCommandName() {
        return "Показать подробный заказ-наряд по ID";
    }
}
