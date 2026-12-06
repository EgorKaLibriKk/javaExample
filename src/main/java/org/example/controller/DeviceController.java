package org.example.controller;

import org.example.entities.Device;
import org.example.service.DeviceService;
import org.example.service.DeviceServiceImpl;

import java.util.List;

/**
 * Контроллер для взаимодействия с модулем техники / устройств.
 */
public class DeviceController {
    private final DeviceService deviceService;

    public DeviceController() {
        this.deviceService = DeviceServiceImpl.getInstance();
    }

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    public Device registerDevice(int clientId, String deviceType, String brand, String model, String serialNumber) {
        return deviceService.registerDevice(clientId, deviceType, brand, model, serialNumber);
    }

    public List<Device> getAllDevices() {
        return deviceService.getAll();
    }

    public Device getDeviceById(int id) {
        return deviceService.getById(id);
    }

    public List<Device> getDevicesByClientId(int clientId) {
        return deviceService.getDevicesByClientId(clientId);
    }

    public Device getDeviceBySerialNumber(String serialNumber) {
        return deviceService.getBySerialNumber(serialNumber);
    }

    public boolean deleteDevice(int id) {
        return deviceService.deleteDevice(id);
    }
}
