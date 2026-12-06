package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.RepairOrderController;
import org.example.entities.RepairOrder;

public class CreateRepairOrderCommand implements Command {
    private final RepairOrderController orderController;

    public CreateRepairOrderCommand(RepairOrderController orderController) {
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Создание новой заявки на ремонт ---");
        int deviceId = ConsoleHelper.readInt("Введите ID устройства");
        String description = ConsoleHelper.readString("Введите описание неисправности");
        String technician = ConsoleHelper.readOptionalString("Введите имя мастера (или оставьте пустым)");

        try {
            RepairOrder order = orderController.createOrder(deviceId, description, technician);
            System.out.println(" Заказ успешно создан: " + order);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при создании заказа: " + e.getMessage());
        }
    }

    @Override
    public String getCommandName() {
        return "Создать заказ на ремонт";
    }
}
