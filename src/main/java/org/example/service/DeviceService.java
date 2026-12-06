package org.example.service;

import org.example.entities.Device;
import java.util.List;

public interface DeviceService extends Service<Device, Integer> {
    Device registerDevice(int clientId, String deviceType, String brand, String model, String serialNumber);
    List<Device> getDevicesByClientId(int clientId);
    Device getBySerialNumber(String serialNumber);
    boolean deleteDevice(int id);
}
