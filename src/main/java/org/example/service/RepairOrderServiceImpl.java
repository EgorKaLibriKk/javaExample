package org.example.service;

import org.example.entities.Client;
import org.example.entities.Device;
import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;
import org.example.repository.ClientRepository;
import org.example.repository.ClientRepositoryInMemImpl;
import org.example.repository.DeviceRepository;
import org.example.repository.DeviceRepositoryInMemImpl;
import org.example.repository.RepairOrderRepository;
import org.example.repository.RepairOrderRepositoryInMemImpl;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RepairOrderServiceImpl implements RepairOrderService {
    private static RepairOrderServiceImpl instance;
    private final RepairOrderRepository orderRepository;
    private final DeviceRepository deviceRepository;
    private final ClientRepository clientRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private RepairOrderServiceImpl() {
        this.orderRepository = RepairOrderRepositoryInMemImpl.getInstance();
        this.deviceRepository = DeviceRepositoryInMemImpl.getInstance();
        this.clientRepository = ClientRepositoryInMemImpl.getInstance();
    }

    public static synchronized RepairOrderService getInstance() {
        if (instance == null) {
            instance = new RepairOrderServiceImpl();
        }
        return instance;
    }

    @Override
    public RepairOrder getById(int id) {
        return orderRepository.getById(id);
    }

    @Override
    public List<RepairOrder> getAll() {
        return orderRepository.getAll();
    }

    @Override
    public RepairOrder createOrder(int deviceId, String problemDescription, String technicianName) {
        Device device = deviceRepository.getById(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("Устройство с ID=" + deviceId + " не найдено в базе! Сначала зарегистрируйте устройство.");
        }
        if (problemDescription == null || problemDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание проблемы не может быть пустым!");
        }

        RepairOrder order = new RepairOrder(
                deviceId,
                problemDescription.trim(),
                (technicianName != null && !technicianName.trim().isEmpty()) ? technicianName.trim() : "Не назначен"
        );
        orderRepository.add(order);
        return order;
    }

    @Override
    public boolean updateStatus(int orderId, OrderStatus status) {
        RepairOrder order = orderRepository.getById(orderId);
        if (order == null || status == null) {
            return false;
        }
        order.setStatus(status);
        orderRepository.update(orderId, order);
        return true;
    }

    @Override
    public boolean updateCost(int orderId, double cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Стоимость ремонта не может быть отрицательной!");
        }
        RepairOrder order = orderRepository.getById(orderId);
        if (order == null) {
            return false;
        }
        order.setCost(cost);
        orderRepository.update(orderId, order);
        return true;
    }

    @Override
    public boolean assignTechnician(int orderId, String technicianName) {
        RepairOrder order = orderRepository.getById(orderId);
        if (order == null) {
            return false;
        }
        order.setTechnicianName(technicianName != null ? technicianName.trim() : "Не назначен");
        orderRepository.update(orderId, order);
        return true;
    }

    @Override
    public List<RepairOrder> getOrdersByStatus(OrderStatus status) {
        return orderRepository.getByStatus(status);
    }

    @Override
    public List<RepairOrder> getOrdersByDeviceId(int deviceId) {
        return orderRepository.getByDeviceId(deviceId);
    }

    @Override
    public String getFullOrderInfo(int orderId) {
        RepairOrder order = orderRepository.getById(orderId);
        if (order == null) {
            return "Заказ с ID=" + orderId + " не найден!";
        }

        Device device = deviceRepository.getById(order.getDeviceId());
        Client client = (device != null) ? clientRepository.getById(device.getClientId()) : null;

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append(String.format("                ЗАКАЗ-НАРЯД НА РЕМОНТ №%d\n", order.getId()));
        sb.append("============================================================\n");
        sb.append(String.format("Статус заказа:       %s\n", order.getStatus().getTitle()));
        sb.append(String.format("Дата создания:       %s\n", order.getCreatedAt() != null ? order.getCreatedAt().format(FORMATTER) : "-"));
        sb.append(String.format("Дата завершения:     %s\n", order.getCompletedAt() != null ? order.getCompletedAt().format(FORMATTER) : "В процессе"));
        sb.append(String.format("Ответственный мастер:%s\n", order.getTechnicianName()));
        sb.append(String.format("Стоимость ремонта:   %.2f руб.\n", order.getCost()));
        sb.append(String.format("Неисправность:       %s\n", order.getProblemDescription()));
        sb.append("------------------------------------------------------------\n");

        if (device != null) {
            sb.append("ИНФОРМАЦИЯ ОБ УСТРОЙСТВЕ:\n");
            sb.append(String.format("  ID устройства:     %d\n", device.getId()));
            sb.append(String.format("  Тип:               %s\n", device.getDeviceType()));
            sb.append(String.format("  Бренд и модель:    %s %s\n", device.getBrand(), device.getModel()));
            sb.append(String.format("  Серийный номер:    %s\n", device.getSerialNumber()));
        } else {
            sb.append("Устройство: [Информация не найдена]\n");
        }
        sb.append("------------------------------------------------------------\n");

        if (client != null) {
            sb.append("ИНФОРМАЦИЯ О КЛИЕНТЕ:\n");
            sb.append(String.format("  ID клиента:        %d\n", client.getId()));
            sb.append(String.format("  ФИО:               %s\n", client.getFullName()));
            sb.append(String.format("  Телефон:           %s\n", client.getPhone()));
            sb.append(String.format("  Email:             %s\n", client.getEmail()));
        } else {
            sb.append("Клиент: [Информация не найдена]\n");
        }
        sb.append("============================================================");

        return sb.toString();
    }

    @Override
    public boolean deleteOrder(int id) {
        return orderRepository.deleteById(id);
    }
}
