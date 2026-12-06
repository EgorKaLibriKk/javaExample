package org.example.service;

import org.example.entities.Client;
import java.util.List;

public interface ClientService extends Service<Client, Integer> {
    Client createClient(String fullName, String phone, String email);
    Client getByPhone(String phone);
    List<Client> findByName(String name);
    boolean updateClient(int id, String fullName, String phone, String email);
    boolean deleteClient(int id);
}
