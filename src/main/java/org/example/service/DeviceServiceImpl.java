package org.example.service;

import org.example.entities.Client;
import org.example.entities.Device;
import org.example.repository.ClientRepository;
import org.example.repository.ClientRepositoryInMemImpl;
import org.example.repository.DeviceRepository;
import org.example.repository.DeviceRepositoryInMemImpl;

import java.util.List;

public class DeviceServiceImpl implements DeviceService {
    private static DeviceServiceImpl instance;
    private final DeviceRepository deviceRepository;
    private final ClientRepository clientRepository;

    private DeviceServiceImpl() {
        this.deviceRepository = DeviceRepositoryInMemImpl.getInstance();
        this.clientRepository = ClientRepositoryInMemImpl.getInstance();
    }

    public static synchronized DeviceService getInstance() {
        if (instance == null) {
            instance = new DeviceServiceImpl();
        }
        return instance;
    }

    @Override
    public Device getById(int id) {
        return deviceRepository.getById(id);
    }

    @Override
    public List<Device> getAll() {
        return deviceRepository.getAll();
    }

    @Override
    public Device registerDevice(int clientId, String deviceType, String brand, String model, String serialNumber) {
        Client client = clientRepository.getById(clientId);
        if (client == null) {
            throw new IllegalArgumentException("Клиент с ID=" + clientId + " не найден! Сначала зарегистрируйте клиента.");
        }
        if (deviceType == null || deviceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип устройства не может быть пустым!");
        }
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Бренд устройства не может быть пустым!");
        }
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Модель устройства не может быть пустой!");
        }

        Device device = new Device(
                clientId,
                deviceType.trim(),
                brand.trim(),
                model.trim(),
                serialNumber != null ? serialNumber.trim() : ""
        );
        deviceRepository.add(device);
        return device;
    }

    @Override
    public List<Device> getDevicesByClientId(int clientId) {
        return deviceRepository.getByClientId(clientId);
    }

    @Override
    public Device getBySerialNumber(String serialNumber) {
        return deviceRepository.getBySerialNumber(serialNumber);
    }

    @Override
    public boolean deleteDevice(int id) {
        return deviceRepository.deleteById(id);
    }
}
