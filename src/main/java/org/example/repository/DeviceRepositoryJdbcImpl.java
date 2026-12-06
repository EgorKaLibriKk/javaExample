package org.example.repository;

import org.example.entities.Device;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeviceRepositoryJdbcImpl implements DeviceRepository {
    private static final DeviceRepositoryJdbcImpl INSTANCE = new DeviceRepositoryJdbcImpl();

    private DeviceRepositoryJdbcImpl() {
    }

    public static DeviceRepository getInstance() {
        return INSTANCE;
    }

    @Override
    public void add(Device device) {
        if (device == null) return;
        String sql = device.getId() > 0
                ? "INSERT INTO devices(id, client_id, device_type, brand, model, serial_number) VALUES(?, ?, ?, ?, ?, ?)"
                : "INSERT INTO devices(client_id, device_type, brand, model, serial_number) VALUES(?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            if (device.getId() > 0) statement.setInt(i++, device.getId());
            statement.setInt(i++, device.getClientId());
            statement.setString(i++, device.getDeviceType());
            statement.setString(i++, device.getBrand());
            statement.setString(i++, device.getModel());
            statement.setString(i, device.getSerialNumber());
            statement.executeUpdate();
            if (device.getId() <= 0) device.setId(lastInsertedId(connection));
        } catch (SQLException e) {
            throw Database.databaseError("добавление устройства", e);
        }
    }

    @Override
    public void removeAll() {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM devices");
            statement.executeUpdate("DELETE FROM sqlite_sequence WHERE name = 'devices'");
        } catch (SQLException e) {
            throw Database.databaseError("очистка устройств", e);
        }
    }

    @Override
    public void update(int id, Device device) {
        if (device == null) return;
        String sql = "UPDATE devices SET client_id=?, device_type=?, brand=?, model=?, serial_number=? WHERE id=?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, device.getClientId());
            statement.setString(2, device.getDeviceType());
            statement.setString(3, device.getBrand());
            statement.setString(4, device.getModel());
            statement.setString(5, device.getSerialNumber());
            statement.setInt(6, id);
            statement.executeUpdate();
            device.setId(id);
        } catch (SQLException e) {
            throw Database.databaseError("изменение устройства", e);
        }
    }

    @Override
    public Device getById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM devices WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw Database.databaseError("поиск устройства по ID", e);
        }
    }

    @Override
    public List<Device> getAll() {
        List<Device> devices = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT * FROM devices ORDER BY id")) {
            while (rs.next()) devices.add(map(rs));
            return devices;
        } catch (SQLException e) {
            throw Database.databaseError("получение списка устройств", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM devices WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw Database.databaseError("удаление устройства", e);
        }
    }

    @Override
    public List<Device> getByClientId(int clientId) {
        List<Device> devices = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM devices WHERE client_id=? ORDER BY id")) {
            statement.setInt(1, clientId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) devices.add(map(rs));
            }
            return devices;
        } catch (SQLException e) {
            throw Database.databaseError("поиск устройств клиента", e);
        }
    }

    @Override
    public Device getBySerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) return null;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM devices WHERE lower(serial_number)=lower(?) LIMIT 1")) {
            statement.setString(1, serialNumber.trim());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw Database.databaseError("поиск устройства по серийному номеру", e);
        }
    }

    private static Device map(ResultSet rs) throws SQLException {
        return new Device(rs.getInt("id"), rs.getInt("client_id"),
                rs.getString("device_type"), rs.getString("brand"),
                rs.getString("model"), rs.getString("serial_number"));
    }

    private static int lastInsertedId(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
