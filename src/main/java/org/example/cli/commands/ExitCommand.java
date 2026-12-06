package org.example.cli.commands;

import org.example.cli.Command;

public class ExitCommand implements Command {
    @Override
    public void execute() {
        System.out.println("\nЗавершение работы сервиса по ремонту техники. До свидания!");
        System.exit(0);
    }

    @Override
    public String getCommandName() {
        return "Выход из программы";
    }
}
