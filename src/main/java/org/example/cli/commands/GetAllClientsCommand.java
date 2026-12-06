package org.example.cli.commands;

import org.example.cli.Command;
import org.example.controller.ClientController;
import org.example.entities.Client;

import java.util.List;

public class GetAllClientsCommand implements Command {
    private final ClientController clientController;

    public GetAllClientsCommand(ClientController clientController) {
        this.clientController = clientController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Список всех клиентов ---");
        List<Client> clients = clientController.getAllClients();
        if (clients.isEmpty()) {
            System.out.println("Список клиентов пуст.");
            return;
        }
        for (Client c : clients) {
            System.out.println(c);
        }
    }

    @Override
    public String getCommandName() {
        return "Показать всех клиентов";
    }
}
