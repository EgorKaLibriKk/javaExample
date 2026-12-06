package org.example.cli.commands;

import org.example.cli.Command;
import org.example.cli.ConsoleHelper;
import org.example.controller.ClientController;
import org.example.entities.Client;

public class AddClientCommand implements Command {
    private final ClientController clientController;

    public AddClientCommand(ClientController clientController) {
        this.clientController = clientController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Регистрация нового клиента ---");
        String fullName = ConsoleHelper.readString("Введите ФИО клиента");
        String phone = ConsoleHelper.readString("Введите номер телефона");
        String email = ConsoleHelper.readOptionalString("Введите Email (необязательно)");

        try {
            Client client = clientController.createClient(fullName, phone, email);
            System.out.println(" Клиент успешно добавлен: " + client);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при добавлении: " + e.getMessage());
        }
    }

    @Override
    public String getCommandName() {
        return "Добавить клиента";
    }
}
