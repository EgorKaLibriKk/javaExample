package org.example.repository;

import org.example.entities.Client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ClientRepositoryInMemImpl implements ClientRepository {
    private static ClientRepositoryInMemImpl instance;

    // In-memory коллекция для хранения клиентов
    private final Map<Integer, Client> storage = new LinkedHashMap<>();
    private int currentId = 1;

    private ClientRepositoryInMemImpl() {
    }

    public static synchronized ClientRepository getInstance() {
        if (instance == null) {
            instance = new ClientRepositoryInMemImpl();
        }
        return instance;
    }

    @Override
    public synchronized void add(Client object) {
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
    public synchronized void update(int id, Client newObject) {
        if (storage.containsKey(id) && newObject != null) {
            newObject.setId(id);
            storage.put(id, newObject);
        }
    }

    @Override
    public synchronized Client getById(int id) {
        return storage.get(id);
    }

    @Override
    public synchronized List<Client> getAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public synchronized boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public synchronized Client getByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return storage.values().stream()
                .filter(c -> phone.trim().equalsIgnoreCase(c.getPhone()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized List<Client> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String query = name.toLowerCase().trim();
        return storage.values().stream()
                .filter(c -> c.getFullName() != null && c.getFullName().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }
}
