package revora.ui.auth;

import java.util.Scanner;

import revora.model.Mechanic;
import revora.manager.MechanicManager;
import revora.enums.MechanicSpecialization;

import revora.utility.InputValidator;
import revora.exception.InvalidEmailException;
import revora.exception.InvalidPhoneException;
import revora.exception.InvalidInputException;

public class MechanicRegistration {

    private Scanner scanner;
    private MechanicManager mechanicManager;

    public MechanicRegistration(
            Scanner scanner,
            MechanicManager mechanicManager) {

        this.scanner = scanner;
        this.mechanicManager = mechanicManager;
    }

    public void registerMechanic() {

        System.out.println("\n============================================================");
        System.out.println("                  MECHANIC REGISTRATION");
        System.out.println("============================================================");
        System.out.println("Enter 0 at any time to return to the previous menu.");
        System.out.println ();
        
        // First Name
        String firstName = getValidName(
                "Enter First Name: ", "first name");

        if (firstName == null) {
            cancelRegistration();
            return;
        }

        // Last Name
        String lastName = getValidName(
                "Enter Last Name: ", "last name");

        if (lastName == null) {
            cancelRegistration();
            return;
        }

        // Email
        String email;

        while (true) {

            System.out.print("Enter Email: ");
            email = scanner.nextLine().trim();

            if (email.equals("0")) {
                cancelRegistration();
                return;
            }

            email = email.toLowerCase();

            try {

                InputValidator.validateEmail(email);

                if (mechanicManager.findMechanicByEmail(email) != null) {

                    System.out.println(
                            "Email already registered. Try another.");

                } else {
                    break;
                }

            } catch (InvalidEmailException e) {

                System.out.println(e.getMessage() + " Try again.");
            }
        }

        // Phone Number
        String phoneNumber;

        while (true) {

            System.out.print("Enter Phone Number: ");
            phoneNumber = scanner.nextLine().trim();

            if (phoneNumber.equals("0")) {
                cancelRegistration();
                return;
            }

            try {

                InputValidator.validatePhone(phoneNumber);

                if (mechanicManager.findMechanicByPhone(phoneNumber)
                        != null) {

                    System.out.println(
                            "Phone number already registered. Try another.");

                } else {
                    break;
                }

            } catch (InvalidPhoneException e) {

                System.out.println(e.getMessage());
            }
        }

        // Specialization
        MechanicSpecialization specialization =
                selectSpecialization();

        if (specialization == null) {
            cancelRegistration();
            return;
        }

        // Password
        String password;

        while (true) {

            System.out.print("Create Password: ");
            password = scanner.nextLine();

            if (password.trim().equals("0")) {
                cancelRegistration();
                return;
            }

            try {

                InputValidator.validatePassword(password);
                break;

            } catch (InvalidInputException e) {

                System.out.println(e.getMessage());
            }
        }

        // Confirm Password
        String confirmPassword;

        while (true) {

            System.out.print("Confirm Password: ");
            confirmPassword = scanner.nextLine();

            if (confirmPassword.trim().equals("0")) {
                cancelRegistration();
                return;
            }

            if (!password.equals(confirmPassword)) {

                System.out.println(
                        "Passwords do not match. Try again.");

            } else {
                break;
            }
        }

        // Generate Mechanic ID
        String mechanicId = mechanicManager.generateMechanicId();

        if (mechanicId == null) {

            System.out.println(
                    "\nUnable to generate Mechanic ID. "
                    + "Please try again later.");

        } else {

            // Create Mechanic
            Mechanic mechanic = new Mechanic(
                    mechanicId,
                    firstName,
                    lastName,
                    email,
                    phoneNumber,
                    password,
                    specialization
            );

            // Save Mechanic
            if (mechanicManager.addMechanic(mechanic)) {

                System.out.println(
                        "\n============================================================");
                System.out.println(
                        "             REGISTRATION SUCCESSFUL!");
                System.out.println(
                        "============================================================");

                System.out.println("WELCOME TO THE REVORA TEAM.");
                System.out.println("YOUR SKILLS. OUR MASTERY.");
                System.out.println();

                System.out.println("YOUR MECHANIC ID: " + mechanicId);
                System.out.println(
                        "YOUR SPECIALIZATION: " + specialization);

                System.out.println(
                        "============================================================");

            } else {

                System.out.println(
                        "\nRegistration failed. "
                        + "Account details already exist.");
            }
        }

        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    // Reusable Name Validation
    private String getValidName(
            String message, String fieldName) {

        String input;

        while (true) {

            System.out.print(message);
            input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {

                InputValidator.validateName(input, fieldName);
                return input;

            } catch (InvalidInputException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    // Select Mechanic Specialization
    private MechanicSpecialization selectSpecialization() {

        MechanicSpecialization[] specializations =
                MechanicSpecialization.values();

        System.out.println("\nAvailable Specializations:");

        for (int i = 0; i < specializations.length; i++) {

            System.out.println(
                    (i + 1) + ". " + specializations[i]);
        }

        System.out.println("0. Return to Previous Menu");

        while (true) {

            System.out.print("\nSelect Your Specialization: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {

                int choice = Integer.parseInt(input);

                if (choice >= 1
                        && choice <= specializations.length) {

                    return specializations[choice - 1];

                } else {

                    System.out.println(
                            "Invalid choice. Select a number from 1 to "
                            + specializations.length + ".");
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }

    // Cancel Registration
    private void cancelRegistration() {

        System.out.println("\nRegistration cancelled.");
        System.out.println("Returning to previous menu...");
    }
}