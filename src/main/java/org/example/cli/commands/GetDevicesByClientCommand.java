package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.DeviceController;
import org.example.entities.Device;

import java.util.List;

public class GetDevicesByClientCommand implements Command {
    private final DeviceController deviceController;

    public GetDevicesByClientCommand(DeviceController deviceController) {
        this.deviceController = deviceController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Поиск устройств по ID клиента ---");
        int clientId = ConsoleHelper.readInt("Введите ID клиента");
        List<Device> devices = deviceController.getDevicesByClientId(clientId);
        if (devices.isEmpty()) {
            System.out.println("Для клиента с ID=" + clientId + " устройства не найдены.");
            return;
        }
        System.out.println("Найденные устройства клиента ID=" + clientId + ":");
        for (Device d : devices) {
            System.out.println(d);
        }
    }

    @Override
    public String getCommandName() {
        return "Показать устройства конкретного клиента";
    }
}
