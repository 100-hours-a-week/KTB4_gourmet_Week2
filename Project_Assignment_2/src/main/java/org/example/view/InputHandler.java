package org.example.view;

import java.util.Scanner;

public class InputHandler {
    private final Scanner scanner = new Scanner(System.in);

    public String inputText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public int parseInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void close() {
        scanner.close();
    }
}