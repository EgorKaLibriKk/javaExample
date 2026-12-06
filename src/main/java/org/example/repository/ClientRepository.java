package org.example.repository;

import org.example.entities.Client;
import java.util.List;

public interface ClientRepository extends Repository<Client, Integer> {
    Client getByPhone(String phone);
    List<Client> findByName(String name);
}
