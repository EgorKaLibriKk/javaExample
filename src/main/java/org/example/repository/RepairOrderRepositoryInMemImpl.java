package org.example.repository;

import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RepairOrderRepositoryInMemImpl implements RepairOrderRepository {
    private static RepairOrderRepositoryInMemImpl instance;

    // In-memory коллекция для хранения заказов на ремонт
    private final Map<Integer, RepairOrder> storage = new LinkedHashMap<>();
    private int currentId = 1;

    private RepairOrderRepositoryInMemImpl() {
    }

    public static synchronized RepairOrderRepository getInstance() {
        if (instance == null) {
            instance = new RepairOrderRepositoryInMemImpl();
        }
        return instance;
    }

    @Override
    public synchronized void add(RepairOrder object) {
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
    public synchronized void update(int id, RepairOrder newObject) {
        if (storage.containsKey(id) && newObject != null) {
            newObject.setId(id);
            storage.put(id, newObject);
        }
    }

    @Override
    public synchronized RepairOrder getById(int id) {
        return storage.get(id);
    }

    @Override
    public synchronized List<RepairOrder> getAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public synchronized boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public synchronized List<RepairOrder> getByStatus(OrderStatus status) {
        if (status == null) {
            return new ArrayList<>();
        }
        return storage.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<RepairOrder> getByDeviceId(int deviceId) {
        return storage.values().stream()
                .filter(o -> o.getDeviceId() == deviceId)
                .collect(Collectors.toList());
    }
}
