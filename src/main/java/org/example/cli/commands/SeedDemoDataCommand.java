package org.example.cli.commands;

import org.example.cli.Command;
import org.example.controller.ClientController;
import org.example.controller.DeviceController;
import org.example.controller.RepairOrderController;
import org.example.entities.Client;
import org.example.entities.Device;
import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;

public class SeedDemoDataCommand implements Command {
    private final ClientController clientController;
    private final DeviceController deviceController;
    private final RepairOrderController orderController;

    public SeedDemoDataCommand(ClientController clientController,
                               DeviceController deviceController,
                               RepairOrderController orderController) {
        this.clientController = clientController;
        this.deviceController = deviceController;
        this.orderController = orderController;
    }

    @Override
    public void execute() {
        System.out.println("\n--- Загрузка демонстрационных данных ---");

        try {
            // Клиенты
            Client c1 = clientController.createClient("Иван Смирнов", "+79161234567", "ivan@example.com");
            Client c2 = clientController.createClient("Анна Кузнецова", "+79269876543", "anna@example.com");
            Client c3 = clientController.createClient("Сергей Попов", "+79035554433", "sergey@example.com");

            // Устройства
            Device d1 = deviceController.registerDevice(c1.getId(), "Смартфон", "Apple", "iPhone 14 Pro", "SN-APPL-98234");
            Device d2 = deviceController.registerDevice(c1.getId(), "Ноутбук", "Apple", "MacBook Pro 14 M2", "SN-MBP-55412");
            Device d3 = deviceController.registerDevice(c2.getId(), "Планшет", "Samsung", "Galaxy Tab S8", "SN-SAMS-11094");
            Device d4 = deviceController.registerDevice(c3.getId(), "Ноутбук", "ASUS", "ROG Zephyrus G14", "SN-ASUS-77821");

            // Заказы на ремонт
            RepairOrder o1 = orderController.createOrder(d1.getId(), "Разбит дисплей после падения", "Алексей Мастеров");
            orderController.updateCost(o1.getId(), 18500.0);
            orderController.updateStatus(o1.getId(), OrderStatus.IN_PROGRESS);

            RepairOrder o2 = orderController.createOrder(d3.getId(), "Не держит зарядку, выключается на 30%", "Дмитрий Ремонтов");
            orderController.updateCost(o2.getId(), 4500.0);
            orderController.updateStatus(o2.getId(), OrderStatus.WAITING_PARTS);

            RepairOrder o3 = orderController.createOrder(d4.getId(), "Перегрев в играх, чистка и замена термопасты", "Алексей Мастеров");
            orderController.updateCost(o3.getId(), 3200.0);
            orderController.updateStatus(o3.getId(), OrderStatus.READY);

            System.out.println(" Демо-данные успешно загружены:");
            System.out.println("  - Добавлено клиентов: 3");
            System.out.println("  - Добавлено техники: 4");
            System.out.println("  - Создано заказов на ремонт: 3");
        } catch (Exception e) {
            System.out.println("Информация: часть или все демо-данные уже загружены (" + e.getMessage() + ")");
        }
    }

    @Override
    public String getCommandName() {
        return "Загрузить тестовые данные (Демо)";
    }
}
