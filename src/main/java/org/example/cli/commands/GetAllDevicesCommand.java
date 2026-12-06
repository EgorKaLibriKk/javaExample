package org.example.cli.commands;

import org.example.cli.Command;
import org.example.controller.DeviceController;
import org.example.entities.Device;

import java.util.List;

public class GetAllDevicesCommand implements Command {
    private final DeviceController deviceController;

    public GetAllDevicesCommand(DeviceController deviceController) {
        this.deviceController = deviceController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Список всех зарегистрированных устройств ---");
        List<Device> devices = deviceController.getAllDevices();
        if (devices.isEmpty()) {
            System.out.println("Список устройств пуст.");
            return;
        }
        for (Device d : devices) {
            System.out.println(d);
        }
    }

    @Override
    public String getCommandName() {
        return "Показать все устройства";
    }
}
