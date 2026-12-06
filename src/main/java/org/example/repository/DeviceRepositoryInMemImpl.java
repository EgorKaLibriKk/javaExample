package org.example.repository;

import org.example.entities.Device;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DeviceRepositoryInMemImpl implements DeviceRepository {
    private static DeviceRepositoryInMemImpl instance;

    // In-memory коллекция для хранения техники/устройств
    private final Map<Integer, Device> storage = new LinkedHashMap<>();
    private int currentId = 1;

    private DeviceRepositoryInMemImpl() {
    }

    public static synchronized DeviceRepository getInstance() {
        if (instance == null) {
            instance = new DeviceRepositoryInMemImpl();
        }
        return instance;
    }

    @Override
    public synchronized void add(Device object) {
        if (object == null) {
            return;
        }
        if (object.getId() <= 0) {
            object.setId(currentId++);
        } else if (object.getId() >= currentId) {
            currentId = object.getId() + 1;
        }
        storage.put(object.getId(), object);
    }

    @Override
    public synchronized void removeAll() {
        storage.clear();
        currentId = 1;
    }

    @Override
    public synchronized void update(int id, Device newObject) {
        if (storage.containsKey(id) && newObject != null) {
            newObject.setId(id);
            storage.put(id, newObject);
        }
    }

    @Override
    public synchronized Device getById(int id) {
        return storage.get(id);
    }

    @Override
    public synchronized List<Device> getAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public synchronized boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public synchronized List<Device> getByClientId(int clientId) {
        return storage.values().stream()
                .filter(d -> d.getClientId() == clientId)
                .collect(Collectors.toList());
    }

    @Override
    public synchronized Device getBySerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            return null;
        }
        return storage.values().stream()
                .filter(d -> serialNumber.trim().equalsIgnoreCase(d.getSerialNumber()))
                .findFirst()
                .orElse(null);
    }
}
