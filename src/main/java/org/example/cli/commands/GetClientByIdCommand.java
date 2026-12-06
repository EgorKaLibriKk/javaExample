package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.ClientController;
import org.example.entities.Client;

public class GetClientByIdCommand implements Command {
    private final ClientController clientController;

    public GetClientByIdCommand(ClientController clientController) {
        this.clientController = clientController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Поиск клиента по ID ---");
        int id = ConsoleHelper.readInt("Введите ID клиента");
        Client client = clientController.getClientById(id);
        if (client == null) {
            System.out.println("Клиент с ID=" + id + " не найден.");
        } else {
            System.out.println("Найден клиент: " + client);
        }
    }

    @Override
    public String getCommandName() {
        return "Найти клиента по ID";
    }
}
