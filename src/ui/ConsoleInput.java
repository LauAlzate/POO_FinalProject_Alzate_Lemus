package ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;


public class ConsoleInput {

    private Scanner scanner;

    public ConsoleInput() {
        scanner = new Scanner(System.in);
    }


    public String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("No more input.");
            }
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("  This field is required.");
        }
    }

    public String readTextOrDefault(String prompt, String defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No more input.");
        }
        String text = scanner.nextLine().trim();
        return text.isEmpty() ? defaultValue : text;
    }

  
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readText(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
            
            }
            System.out.println("  Type a number between " + min + " and " + max + ".");
        }
    }

  
    public double readDouble(String prompt, double min) {
        while (true) {
            String text = readText(prompt);
            try {
                double value = Double.parseDouble(text);
                if (value >= min) {
                    return value;
                }
            } catch (NumberFormatException e) {
                
            }
            System.out.println("  Type a number greater than or equal to " + min + ".");
        }
    }

   
    public LocalDate readDate(String prompt) {
        while (true) {
            String text = readText(prompt + " (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date.");
            }
        }
    }

    public LocalDate readDateOrDefault(String prompt, LocalDate defaultDate) {
        while (true) {
            String text = readTextOrDefault(prompt + " (yyyy-MM-dd)", defaultDate.toString());
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date. Example: 2026-01-31");
            }
        }
    }

  
    public boolean confirm(String prompt) {
        while (true) {
            String text = readText(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("s")) {
                return true;
            }
            if (text.equals("n")) {
                return false;
            }
            System.out.println("  Answer y or n.");
        }
    }
}
