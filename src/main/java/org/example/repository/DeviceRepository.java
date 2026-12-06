package org.example.repository;

import org.example.entities.Device;
import java.util.List;

public interface DeviceRepository extends Repository<Device, Integer> {
    List<Device> getByClientId(int clientId);
    Device getBySerialNumber(String serialNumber);
}
