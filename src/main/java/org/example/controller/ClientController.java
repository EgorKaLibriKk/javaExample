package org.example.controller;

import org.example.entities.Client;
import org.example.service.ClientService;
import org.example.service.ClientServiceImpl;

import java.util.List;

/**
 * Контроллер для взаимодействия с модулем клиентов.
 * Передает запросы из слоя представления (CLI) в сервисный слой.
 */
public class ClientController {
    private final ClientService clientService;

    public ClientController() {
        this.clientService = ClientServiceImpl.getInstance();
    }

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    public Client createClient(String fullName, String phone, String email) {
        return clientService.createClient(fullName, phone, email);
    }

    public List<Client> getAllClients() {
        return clientService.getAll();
    }

    public Client getClientById(int id) {
        return clientService.getById(id);
    }

    public Client getClientByPhone(String phone) {
        return clientService.getByPhone(phone);
    }

    public List<Client> searchClientsByName(String name) {
        return clientService.findByName(name);
    }

    public boolean updateClient(int id, String fullName, String phone, String email) {
        return clientService.updateClient(id, fullName, phone, email);
    }

    public boolean deleteClient(int id) {
        return clientService.deleteClient(id);
    }
}
