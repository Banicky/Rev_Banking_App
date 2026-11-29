package com.banking.app.presentations;

import java.util.InputMismatchException;
import java.util.Scanner;
import com.banking.app.services.CustomerService;
import com.banking.app.customExceptions.DuplicateEmailException;
import com.banking.app.models.Customer;

// The presentation layer manages all console-based interaction with the user.

// Responsibilities include:

// Displaying menus and available actions appropriate to the logged-in user's role (customer or employee)
// Reading and validating console input
// Displaying results and error messages
// Sending user requests to the service layer
// Avoiding direct database access and business logic

public class Presentation {
    private final Scanner scanner = new Scanner(System.in);
    private CustomerService customerService;

    public Presentation(CustomerService customerService) {
        this.customerService = customerService;
    }

    public void start() {
        boolean keepRunning = true;

        while (keepRunning) {
            System.out.println("Welcome to our banking app!");
            System.out.println("(1) Customer Login");
            System.out.println("(2) Customer Registration");
            System.out.println("(3) Employee Login");
            System.out.println("(4) Exit");
            System.out.print("Enter choice: ");

            String userResponseStr = scanner.nextLine().trim();
            int userResponseInt = 0;
            try {
                userResponseInt = Integer.valueOf(userResponseStr);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid option number");
                return;
            }

            String firstName = "";
            String lastName = "";
            String email = "";
            String phoneNumber = "";
            String password = "";

            // This single variable will determine which part of the
            // menu we're at, and thus the options we can choose from
            String menuState = "Home";

            switch (userResponseInt) {

                // Customer Login
                case 1:
                    System.out.print("Enter Email: ");
                    email = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    password = scanner.nextLine();

                    if (customerService.login(email, password).isPresent()) {
                        System.out.println("Customer Login Successful!");
                        menuState = "CustomerHome";
                    } else {
                        System.out.println("Account credentials are incorrect or doesn't exist");
                    }

                    break;

                // Customer Registration
                case 2:
                    System.out.print("Enter First Name: ");
                    firstName = scanner.nextLine();
                    System.out.print("Enter Last Name: ");
                    lastName = scanner.nextLine();
                    System.out.print("Enter an Email: ");
                    email = scanner.nextLine();
                    System.out.print("Enter Phone Number: ");
                    phoneNumber = scanner.nextLine();
                    System.out.print("Enter a Password: ");
                    password = scanner.nextLine();

                    try {
                        Customer result = customerService.register(firstName, lastName, email, phoneNumber, password);
                        if (result != null) {
                            System.out.println("Customer registration success!");
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());

                    } catch (DuplicateEmailException e) {
                        System.out.println(e.getMessage());

                    } catch (Exception e) {
                        System.out.println("General exception caught");
                    }

                    break;

                // Employee Login
                case 3:
                    break;
                
                // Exit
                case 4:
                    keepRunning = false;
                    return;

                default:
                    System.out.println("Invalid input");
                    return;
            }


            // Interface for a logged in customer
            System.out.println("");
            if (menuState.equals("CustomerHome")) {
                System.out.println("(1) Update Profile Information");
                System.out.println("(2) Open Checking Account");
                System.out.println("(3) Open Savings Account");
                System.out.println("(4) View Checking Balance");
                System.out.println("(5) View Savings Balance");
                System.out.println("(6) Close an Account");
                System.out.println("(7) Exit");
            }
        }
    }
}
