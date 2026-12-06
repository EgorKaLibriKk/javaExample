package org.example.repository;

import org.example.entities.OrderStatus;
import org.example.entities.RepairOrder;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RepairOrderRepositoryJdbcImpl implements RepairOrderRepository {
    private static final RepairOrderRepositoryJdbcImpl INSTANCE = new RepairOrderRepositoryJdbcImpl();

    private RepairOrderRepositoryJdbcImpl() {
    }

    public static RepairOrderRepository getInstance() {
        return INSTANCE;
    }

    @Override
    public void add(RepairOrder order) {
        if (order == null) return;
        String sql = order.getId() > 0
                ? "INSERT INTO repair_orders(id, device_id, problem_description, status, cost, technician_name, created_at, completed_at) VALUES(?, ?, ?, ?, ?, ?, ?, ?)"
                : "INSERT INTO repair_orders(device_id, problem_description, status, cost, technician_name, created_at, completed_at) VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            if (order.getId() > 0) statement.setInt(i++, order.getId());
            statement.setInt(i++, order.getDeviceId());
            statement.setString(i++, order.getProblemDescription());
            statement.setString(i++, order.getStatus().name());
            statement.setDouble(i++, order.getCost());
            statement.setString(i++, order.getTechnicianName());
            statement.setString(i++, order.getCreatedAt().toString());
            statement.setString(i, order.getCompletedAt() == null ? null : order.getCompletedAt().toString());
            statement.executeUpdate();
            if (order.getId() <= 0) order.setId(lastInsertedId(connection));
        } catch (SQLException e) {
            throw Database.databaseError("добавление заказа", e);
        }
    }

    @Override
    public void removeAll() {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM repair_orders");
            statement.executeUpdate("DELETE FROM sqlite_sequence WHERE name = 'repair_orders'");
        } catch (SQLException e) {
            throw Database.databaseError("очистка заказов", e);
        }
    }

    @Override
    public void update(int id, RepairOrder order) {
        if (order == null) return;
        String sql = """
                UPDATE repair_orders
                SET device_id=?, problem_description=?, status=?, cost=?, technician_name=?,
                    created_at=?, completed_at=?
                WHERE id=?
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, order.getDeviceId());
            statement.setString(2, order.getProblemDescription());
            statement.setString(3, order.getStatus().name());
            statement.setDouble(4, order.getCost());
            statement.setString(5, order.getTechnicianName());
            statement.setString(6, order.getCreatedAt().toString());
            statement.setString(7, order.getCompletedAt() == null ? null : order.getCompletedAt().toString());
            statement.setInt(8, id);
            statement.executeUpdate();
            order.setId(id);
        } catch (SQLException e) {
            throw Database.databaseError("изменение заказа", e);
        }
    }

    @Override
    public RepairOrder getById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM repair_orders WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw Database.databaseError("поиск заказа по ID", e);
        }
    }

    @Override
    public List<RepairOrder> getAll() {
        List<RepairOrder> orders = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT * FROM repair_orders ORDER BY id")) {
            while (rs.next()) orders.add(map(rs));
            return orders;
        } catch (SQLException e) {
            throw Database.databaseError("получение списка заказов", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM repair_orders WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw Database.databaseError("удаление заказа", e);
        }
    }

    @Override
    public List<RepairOrder> getByStatus(OrderStatus status) {
        List<RepairOrder> orders = new ArrayList<>();
        if (status == null) return orders;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM repair_orders WHERE status=? ORDER BY id")) {
            statement.setString(1, status.name());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) orders.add(map(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw Database.databaseError("фильтрация заказов по статусу", e);
        }
    }

    @Override
    public List<RepairOrder> getByDeviceId(int deviceId) {
        List<RepairOrder> orders = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM repair_orders WHERE device_id=? ORDER BY id")) {
            statement.setInt(1, deviceId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) orders.add(map(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw Database.databaseError("поиск заказов по устройству", e);
        }
    }

    private static RepairOrder map(ResultSet rs) throws SQLException {
        RepairOrder order = new RepairOrder(
                rs.getInt("id"),
                rs.getInt("device_id"),
                rs.getString("problem_description"),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getDouble("cost"),
                rs.getString("technician_name")
        );
        order.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        String completedAt = rs.getString("completed_at");
        order.setCompletedAt(completedAt == null ? null : LocalDateTime.parse(completedAt));
        return order;
    }

    private static int lastInsertedId(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
