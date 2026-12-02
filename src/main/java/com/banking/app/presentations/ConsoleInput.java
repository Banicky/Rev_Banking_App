package com.banking.app.presentations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

// Shared console input helper used by every menu.
public class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    // Keep asking for user input until they enter a number between min and max
    public int readChoice(String menu, int min, int max) {
        while (true) {
            System.out.println("");
            System.out.println(menu);
            System.out.print("Enter choice: ");

            String userResponseStr = scanner.nextLine().strip();
            try {
                int choice = Integer.parseInt(userResponseStr);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // catches and prints the line below
            }

            System.out.println("Invalid option, please enter a number from " + min + " to " + max);
        }
    }

    // Read user input exactly as its received
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public int readLineAsInt(String prompt) {
        System.out.print(prompt);
        
        String userInput = scanner.nextLine();
        int result = 0;
        try {
            int userInputInt = Integer.valueOf(userInput);
            result = userInputInt;
        } catch (NumberFormatException e) {
            System.out.println("Input must be an integer");
        }
        return result;
    }


    public BigDecimal readLineAsBigDecimal(String prompt) {
        System.out.print(prompt);
        
        String userInput = scanner.nextLine();
        BigDecimal result = new BigDecimal(0);
        try {
            result = new BigDecimal(userInput);
        } catch (NumberFormatException e) {
            System.out.println("Input must be a valid number");
        }
        return result;
    }

    
    public LocalDate readLineAsOptionalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String userInput = scanner.nextLine().strip();
            if (userInput.isEmpty()) {
                return null;
            }

            try {
                return LocalDate.parse(userInput);
            } catch (DateTimeParseException e) {
                System.out.println("Date must be in yyyy-MM-dd format (e.g. 2026-12-01)");
            }
        }
    }
}
