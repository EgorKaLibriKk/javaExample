package org.example;

import org.example.cli.Menu;
import org.example.repository.Database;

public class Main {
    public static void main(String[] args) {
        try {
            Database.initialize();
            System.out.println("SQLite: база данных готова.");
            Menu.run();
        } catch (Exception e) {
            System.err.println("Не удалось запустить приложение: " + e.getMessage());
            e.printStackTrace();
        }
    }
}