package org.example.cli;

import org.example.cli.commands.*;
import org.example.controller.ClientController;
import org.example.controller.DeviceController;
import org.example.controller.RepairOrderController;

import java.util.Scanner;

public class Menu {
    private static final Scanner scn = new Scanner(System.in);

    private static final ClientController clientController = new ClientController();
    private static final DeviceController deviceController = new DeviceController();
    private static final RepairOrderController orderController = new RepairOrderController();

    private static final Command[] commands = new Command[]{
            // Клиенты
            new AddClientCommand(clientController),
            new GetAllClientsCommand(clientController),
            new GetClientByIdCommand(clientController),

            // Техника / Устройства
            new AddDeviceCommand(deviceController),
            new GetAllDevicesCommand(deviceController),
            new GetDevicesByClientCommand(deviceController),

            // Заказы на ремонт
            new CreateRepairOrderCommand(orderController),
            new GetAllOrdersCommand(orderController),
            new GetOrderDetailsCommand(orderController),
            new UpdateOrderStatusCommand(orderController),
            new UpdateOrderCostCommand(orderController),
            new FilterOrdersByStatusCommand(orderController),

            // Сервисные команды
            new SeedDemoDataCommand(clientController, deviceController, orderController),
            new ExitCommand()
    };

    public static void run() {
        System.out.println("=================================================");
        System.out.println("       СЕРВИСНЫЙ ЦЕНТР ПО РЕМОНТУ ТЕХНИКИ        ");
        System.out.println("=================================================");

        while (true) {
            System.out.println("\n--- Меню операций ---");
            for (int i = 1; i <= commands.length; i++) {
                System.out.printf("%2d. %s\n", i, commands[i - 1].getCommandName());
            }
            System.out.print("\nВведите номер команды (-1 для выхода): ");

            String input = scn.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            int inputCommand;
            try {
                inputCommand = Integer.parseInt(input);
            } catch (NumberFormatException nfe) {
                System.out.println("Неверная команда! Пожалуйста, введите число.");
                continue;
            }

            if (inputCommand == -1 || inputCommand == 0) {
                System.out.println("Выход из программы.");
                return;
            }

            if (inputCommand < 1 || inputCommand > commands.length) {
                System.out.println("Неверный номер команды. Введите число от 1 до " + commands.length);
                continue;
            }

            try {
                commands[inputCommand - 1].execute();
            } catch (Exception e) {
                System.out.println("Ошибка при выполнении команды: " + e.getMessage());
            }
        }
    }
}
