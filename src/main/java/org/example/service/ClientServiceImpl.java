package org.example.service;

import org.example.entities.Client;
import org.example.repository.ClientRepository;
import org.example.repository.ClientRepositoryInMemImpl;

import java.util.List;

public class ClientServiceImpl implements ClientService {
    private static ClientServiceImpl instance;
    private final ClientRepository clientRepository;

    private ClientServiceImpl() {
        this.clientRepository = ClientRepositoryInMemImpl.getInstance();
    }

    public static synchronized ClientService getInstance() {
        if (instance == null) {
            instance = new ClientServiceImpl();
        }
        return instance;
    }

    @Override
    public Client getById(int id) {
        return clientRepository.getById(id);
    }

    @Override
    public List<Client> getAll() {
        return clientRepository.getAll();
    }

    @Override
    public Client createClient(String fullName, String phone, String email) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ФИО клиента не может быть пустым!");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер телефона не может быть пустым!");
        }

        Client existing = clientRepository.getByPhone(phone);
        if (existing != null) {
            throw new IllegalArgumentException("Клиент с номером телефона " + phone + " уже существует (ID: " + existing.getId() + ")!");
        }

        Client client = new Client(fullName.trim(), phone.trim(), email != null ? email.trim() : "");
        clientRepository.add(client);
        return client;
    }

    @Override
    public Client getByPhone(String phone) {
        return clientRepository.getByPhone(phone);
    }

    @Override
    public List<Client> findByName(String name) {
        return clientRepository.findByName(name);
    }

    @Override
    public boolean updateClient(int id, String fullName, String phone, String email) {
        Client client = clientRepository.getById(id);
        if (client == null) {
            return false;
        }
        if (fullName != null && !fullName.trim().isEmpty()) {
            client.setFullName(fullName.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            client.setPhone(phone.trim());
        }
        if (email != null) {
            client.setEmail(email.trim());
        }
        clientRepository.update(id, client);
        return true;
    }

    @Override
    public boolean deleteClient(int id) {
        return clientRepository.deleteById(id);
    }
}
