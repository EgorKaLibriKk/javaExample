package org.example.repository;

import org.example.entities.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepositoryJdbcImpl implements ClientRepository {
    private static final ClientRepositoryJdbcImpl INSTANCE = new ClientRepositoryJdbcImpl();

    private ClientRepositoryJdbcImpl() {
    }

    public static ClientRepository getInstance() {
        return INSTANCE;
    }

    @Override
    public void add(Client client) {
        if (client == null) return;
        String sql = client.getId() > 0
                ? "INSERT INTO clients(id, full_name, phone, email) VALUES(?, ?, ?, ?)"
                : "INSERT INTO clients(full_name, phone, email) VALUES(?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            if (client.getId() > 0) statement.setInt(index++, client.getId());
            statement.setString(index++, client.getFullName());
            statement.setString(index++, client.getPhone());
            statement.setString(index, client.getEmail());
            statement.executeUpdate();
            if (client.getId() <= 0) client.setId(lastInsertedId(connection));
        } catch (SQLException e) {
            throw Database.databaseError("добавление клиента", e);
        }
    }

    @Override
    public void removeAll() {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM clients");
            statement.executeUpdate("DELETE FROM sqlite_sequence WHERE name = 'clients'");
        } catch (SQLException e) {
            throw Database.databaseError("очистка клиентов", e);
        }
    }

    @Override
    public void update(int id, Client client) {
        if (client == null) return;
        String sql = "UPDATE clients SET full_name=?, phone=?, email=? WHERE id=?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getFullName());
            statement.setString(2, client.getPhone());
            statement.setString(3, client.getEmail());
            statement.setInt(4, id);
            statement.executeUpdate();
            client.setId(id);
        } catch (SQLException e) {
            throw Database.databaseError("изменение клиента", e);
        }
    }

    @Override
    public Client getById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, full_name, phone, email FROM clients WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw Database.databaseError("поиск клиента по ID", e);
        }
    }

    @Override
    public List<Client> getAll() {
        List<Client> clients = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT id, full_name, phone, email FROM clients ORDER BY id")) {
            while (rs.next()) clients.add(map(rs));
            return clients;
        } catch (SQLException e) {
            throw Database.databaseError("получение списка клиентов", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM clients WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw Database.databaseError("удаление клиента", e);
        }
    }

    @Override
    public Client getByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return null;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, full_name, phone, email FROM clients WHERE lower(phone)=lower(?) LIMIT 1")) {
            statement.setString(1, phone.trim());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw Database.databaseError("поиск клиента по телефону", e);
        }
    }

    @Override
    public List<Client> findByName(String name) {
        List<Client> clients = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) return clients;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, full_name, phone, email FROM clients WHERE lower(full_name) LIKE ? ORDER BY id")) {
            statement.setString(1, "%" + name.trim().toLowerCase() + "%");
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) clients.add(map(rs));
            }
            return clients;
        } catch (SQLException e) {
            throw Database.databaseError("поиск клиентов по имени", e);
        }
    }

    private static Client map(ResultSet rs) throws SQLException {
        return new Client(rs.getInt("id"), rs.getString("full_name"),
                rs.getString("phone"), rs.getString("email"));
    }

    private static int lastInsertedId(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
