package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.DeviceController;
import org.example.entities.Device;

public class AddDeviceCommand implements Command {
    private final DeviceController deviceController;

    public AddDeviceCommand(DeviceController deviceController) {
        this.deviceController = deviceController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Регистрация устройства в сервисе ---");
        int clientId = ConsoleHelper.readInt("Введите ID владельца (клиента)");
        String deviceType = ConsoleHelper.readString("Введите тип устройства (напр., Смартфон, Ноутбук, Телевизор)");
        String brand = ConsoleHelper.readString("Введите бренд (напр., Apple, Samsung, ASUS)");
        String model = ConsoleHelper.readString("Введите модель (напр., iPhone 14, ZenBook 14)");
        String serialNumber = ConsoleHelper.readOptionalString("Введите серийный номер");

        try {
            Device device = deviceController.registerDevice(clientId, deviceType, brand, model, serialNumber);
            System.out.println(" Устройство успешно зарегистрировано: " + device);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при регистрации: " + e.getMessage());
        }
    }

    @Override
    public String getCommandName() {
        return "Зарегистрировать технику / устройство";
    }
}
