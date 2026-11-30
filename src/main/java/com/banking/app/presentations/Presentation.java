package com.banking.app.presentations;

import java.util.InputMismatchException;
import java.util.Optional;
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


    private Integer getUserChoice(String userResponseStr) {
        Integer result = null;
        try {
            result = Integer.valueOf(userResponseStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
        }
        return result;
    }


    public void start() {
        // This single variable will determine which part of the
        // menu we're at, and thus the options we can choose from
        String menuState = "Home";
        Customer loggedInUser = null;


        while (true) {
            System.out.println("");
            System.out.println("Welcome to our banking app!");
            System.out.println("(1) Customer Login");
            System.out.println("(2) Customer Registration");
            System.out.println("(3) Employee Login");
            System.out.println("(4) Exit");
            System.out.print("Enter choice: ");

            String userResponseStr = scanner.nextLine().strip();
            Integer userResponseInt = getUserChoice(userResponseStr);
            if (userResponseInt == null) {
                return;
            }

            String firstName = "";
            String lastName = "";
            String email = "";
            String phoneNumber = "";
            String password = "";

            switch (userResponseInt) {

                // Customer Login
                case 1:
                    System.out.print("Enter Email: ");
                    email = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    password = scanner.nextLine();

                    Optional<Customer> userRecord = customerService.login(email, password);
                    if (userRecord.isPresent()) {
                        System.out.println("Customer Login Successful!");
                        menuState = "CustomerHome";
                        loggedInUser = userRecord.get();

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
                    return;

                default:
                    System.out.println("Invalid option number");
            }

            if (!menuState.equals("Home")) {
                break;
            }
        }


        // Interface for a logged in customer
        if (menuState.equals("CustomerHome")) {
            while (true) {
                System.out.println("");
                System.out.println("Welcome " + loggedInUser.getFirstName());
                System.out.println("(1) Update Profile Information");
                System.out.println("(2) Open Checking Account");
                System.out.println("(3) Open Savings Account");
                System.out.println("(4) View Checking Balance");
                System.out.println("(5) View Savings Balance");
                System.out.println("(6) Close an Account");
                System.out.println("(7) Exit");
                System.out.print("Enter choice: ");

                String userResponseStr = scanner.nextLine().strip();
                Integer userResponseInt = getUserChoice(userResponseStr);
                if (userResponseInt == null) {
                    return;
                }

                switch (userResponseInt) {

                    // Update Profile Info
                    case 1 -> {
                        System.out.println("");                        
                        System.out.println("Profile Info Change");
                        System.out.println("(1) Update First Name");
                        System.out.println("(2) Update Last Name");
                        System.out.println("(3) Update Email");
                        System.out.println("(4) Update Phone Number");
                        System.out.println("(5) Update Password");
                        System.out.println("(6) <- Back");
                        System.out.print("Enter choice: ");
                        userResponseStr = scanner.nextLine().strip();
                        userResponseInt = getUserChoice(userResponseStr);
                        if (userResponseInt == null) {
                            return;
                        }

                        try {
                            switch (userResponseInt) {
                                case 1 -> {
                                    System.out.print("Enter New First Name: ");
                                    userResponseStr = scanner.nextLine().strip();
                                    boolean result = customerService.updateGeneralInfo(loggedInUser, "first_name", userResponseStr);
                                    if (result == true) {
                                        loggedInUser.setFirstName(userResponseStr);
                                    }
                                }

                                case 2 -> {
                                    System.out.print("Enter New Last Name: ");
                                    userResponseStr = scanner.nextLine().strip();
                                    boolean result = customerService.updateGeneralInfo(loggedInUser, "last_name", userResponseStr);
                                    if (result) {
                                        loggedInUser.setLastName(userResponseStr);
                                    }
                                }

                                case 3 -> {
                                    System.out.print("Enter New Email: ");
                                    userResponseStr = scanner.nextLine().strip();
                                    boolean result = customerService.updateGeneralInfo(loggedInUser, "email", userResponseStr);
                                    if (result) {
                                        loggedInUser.setEmail(userResponseStr);
                                    }
                                }
                                    
                                case 4 -> {
                                    System.out.print("Enter New Phone Number: ");
                                    userResponseStr = scanner.nextLine().strip();
                                    boolean result = customerService.updateGeneralInfo(loggedInUser, "phone", userResponseStr);
                                    if (result) {
                                        loggedInUser.setPhoneNumber(userResponseStr);
                                    }
                                }

                                case 5 -> {
                                    System.out.print("Enter New Password: ");
                                    userResponseStr = scanner.nextLine().strip();
                                    customerService.updateGeneralInfo(loggedInUser, "password_hash", userResponseStr);
                                }

                                case 6 -> {break;}
                            }

                        } catch (DuplicateEmailException e) {
                            System.out.println(e.getMessage());

                        } catch (IllegalArgumentException e) {
                            System.out.println(e.getMessage());
                        }
                        
                    }

                    // Exit
                    case 7 -> {
                        return;
                    }
                    
                    default -> {
                        System.out.println("Invalid option number");
                    }
                        
                }    
            }
        }

    }
}
