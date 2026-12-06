package org.example.cli;

import java.util.Scanner;

/**
 * Утилитный класс для безопасного считывания ввода пользователя из консоли.
 */
public class ConsoleHelper {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static String readString(String prompt) {
        System.out.print(prompt + ": ");
        String line = SCANNER.nextLine().trim();
        while (line.isEmpty()) {
            System.out.print("Значение не может быть пустым. Повторите ввод: ");
            line = SCANNER.nextLine().trim();
        }
        return line;
    }

    public static String readOptionalString(String prompt) {
        System.out.print(prompt + ": ");
        return SCANNER.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: пожалуйста, введите корректное целое число.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = SCANNER.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: пожалуйста, введите число (например, 1200 или 3500.50).");
            }
        }
    }
}
