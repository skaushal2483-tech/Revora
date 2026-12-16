package revora.ui.mechanic.profile;

import java.util.Scanner;

import revora.model.Mechanic;
import revora.manager.MechanicManager;
import revora.enums.MechanicSpecialization;

import revora.utility.InputValidator;

import revora.exception.InvalidEmailException;
import revora.exception.InvalidPhoneException;
import revora.exception.InvalidInputException;

public class MechanicProfile {

    private Scanner scanner;
    private Mechanic mechanic;
    private MechanicManager mechanicManager;

    public MechanicProfile(
            Scanner scanner,
            Mechanic mechanic,
            MechanicManager mechanicManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.mechanicManager = mechanicManager;
    }

    // Main Profile Screen
    public void displayProfile() {

        int choice = 0;

        do {

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                       MY PROFILE");
            System.out.println("============================================================");
            System.out.println("  MECHANIC ID    : " + mechanic.getMechanicId());
            System.out.println("  FIRST NAME     : " + mechanic.getFirstName());
            System.out.println("  LAST NAME      : " + mechanic.getLastName());
            System.out.println("  EMAIL          : " + mechanic.getEmail());
            System.out.println("  PHONE NUMBER   : " + mechanic.getPhoneNumber());
            System.out.println("  SPECIALIZATION : " + mechanic.getSpecialization());
            System.out.println("  ACCOUNT STATUS : "
                    + (mechanic.isActive() ? "ACTIVE" : "INACTIVE"));
            System.out.println("============================================================");
            System.out.println("  1. Edit Profile");
            System.out.println("  2. Delete Account");
            System.out.println("  3. Exit");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            try {

                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1:
                        editProfile();
                        break;

                    case 2:
                        if (deleteAccount()) {
                            return;
                        }
                        break;

                    case 3:
                        System.out.println("\n  Returning to Dashboard...");
                        break;

                    default:
                        System.out.println("\n  Invalid choice!");
                        pause();
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "\n  Please enter a valid numeric choice.");
                pause();
            }

        } while (choice != 3);
    }

    // Edit Profile Menu
    private void editProfile() {

        int choice = 0;

        do {

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                     EDIT PROFILE");
            System.out.println("============================================================");
            System.out.println("  1. Edit First Name");
            System.out.println("  2. Edit Last Name");
            System.out.println("  3. Edit Email");
            System.out.println("  4. Edit Phone Number");
            System.out.println("  5. Change Specialization");
            System.out.println("  6. Change Password");
            System.out.println("  7. Exit");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            try {

                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1:
                        editFirstName();
                        break;

                    case 2:
                        editLastName();
                        break;

                    case 3:
                        editEmail();
                        break;

                    case 4:
                        editPhoneNumber();
                        break;

                    case 5:
                        changeSpecialization();
                        break;

                    case 6:
                        changePassword();
                        break;

                    case 7:
                        System.out.println(
                                "\n  Returning to My Profile...");
                        break;

                    default:
                        System.out.println("\n  Invalid choice!");
                        pause();
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "\n  Please enter a valid numeric choice.");
                pause();
            }

        } while (choice != 7);
    }

    // Edit First Name
    private void editFirstName() {

        String firstName = getValidName(
                "  Enter New First Name: ", "First Name");

        String oldValue = mechanic.getFirstName();

        mechanic.setFirstName(firstName);

        saveChanges(oldValue, "FIRST_NAME");
    }

    // Edit Last Name
    private void editLastName() {

        String lastName = getValidName(
                "  Enter New Last Name: ", "Last Name");

        String oldValue = mechanic.getLastName();

        mechanic.setLastName(lastName);

        saveChanges(oldValue, "LAST_NAME");
    }

    // Edit Email
    private void editEmail() {

        String email;

        while (true) {

            System.out.print("  Enter New Email: ");
            email = scanner.nextLine().trim().toLowerCase();

            try {

                InputValidator.validateEmail(email);

            } catch (InvalidEmailException e) {

                System.out.println("  " + e.getMessage());
                continue;
            }

            Mechanic existingMechanic = mechanicManager.findMechanicByEmail(email);

            if (existingMechanic != null
                    && !existingMechanic.getMechanicId()
                            .equals(mechanic.getMechanicId())) {

                System.out.println("  Email already registered.");
                continue;
            }

            break;
        }

        String oldValue = mechanic.getEmail();

        mechanic.setEmail(email);

        if (mechanicManager.updateMechanic(mechanic)) {

            System.out.println(
                    "\n  Email updated successfully!");

        } else {

            mechanic.setEmail(oldValue);

            System.out.println(
                    "\n  Unable to save email.");
        }

        pause();
    }

    // Edit Phone Number
    private void editPhoneNumber() {

        String phone;

        while (true) {

            System.out.print("  Enter New Phone Number: ");
            phone = scanner.nextLine().trim();

            try {

                InputValidator.validatePhone(phone);

            } catch (InvalidPhoneException e) {

                System.out.println("  " + e.getMessage());
                continue;
            }

            Mechanic existingMechanic = mechanicManager.findMechanicByPhone(phone);

            if (existingMechanic != null
                    && !existingMechanic.getMechanicId()
                            .equals(mechanic.getMechanicId())) {

                System.out.println(
                        "  Phone number already registered.");
                continue;
            }

            break;
        }

        String oldValue = mechanic.getPhoneNumber();

        mechanic.setPhoneNumber(phone);

        if (mechanicManager.updateMechanic(mechanic)) {

            System.out.println(
                    "\n  Phone number updated successfully!");

        } else {

            mechanic.setPhoneNumber(oldValue);

            System.out.println(
                    "\n  Unable to save phone number.");
        }

        pause();
    }

    // Change Specialization
    private void changeSpecialization() {

        MechanicSpecialization[] specializations = MechanicSpecialization.values();

        System.out.println("\n  AVAILABLE SPECIALIZATIONS:");

        for (int i = 0; i < specializations.length; i++) {

            System.out.println(
                    "  " + (i + 1) + ". " + specializations[i]);
        }

        while (true) {

            System.out.print("\n  Select New Specialization: ");

            try {

                int choice = Integer.parseInt(scanner.nextLine());

                if (choice < 1 || choice > specializations.length) {

                    System.out.println("  Invalid choice!");
                    continue;
                }

                MechanicSpecialization oldValue = mechanic.getSpecialization();

                mechanic.setSpecialization(
                        specializations[choice - 1]);

                if (mechanicManager.updateMechanic(mechanic)) {

                    System.out.println(
                            "\n  Specialization updated successfully!");

                } else {

                    mechanic.setSpecialization(oldValue);

                    System.out.println(
                            "\n  Unable to save specialization.");
                }

                break;

            } catch (NumberFormatException e) {

                System.out.println(
                        "  Please enter a valid number.");
            }
        }

        pause();
    }

    // Change Password
    private void changePassword() {

        System.out.println("\n============================================================");
        System.out.println("                     CHANGE PASSWORD");
        System.out.println("============================================================");

        System.out.print("  Enter Current Password: ");
        String currentPassword = scanner.nextLine();

        if (!mechanic.getPassword().equals(currentPassword)) {

            System.out.println("\n  Incorrect current password.");
            pause();
            return;
        }

        String newPassword;

        while (true) {

            System.out.print("  Enter New Password: ");
            newPassword = scanner.nextLine();

            try {

                InputValidator.validatePassword(newPassword);

            } catch (InvalidInputException e) {

                System.out.println("\n  " + e.getMessage());
                continue;
            }

            if (newPassword.equals(currentPassword)) {

                System.out.println(
                        "\n  New password must differ from current password.");
                continue;
            }

            break;
        }

        while (true) {

            System.out.print("  Confirm New Password: ");
            String confirmPassword = scanner.nextLine();

            if (newPassword.equals(confirmPassword)) {
                break;
            }

            System.out.println(
                    "  Passwords do not match. Try again.");
        }

        String oldValue = mechanic.getPassword();

        mechanic.setPassword(newPassword);

        if (mechanicManager.updateMechanic(mechanic)) {

            System.out.println(
                    "\n  Password changed successfully!");

        } else {

            mechanic.setPassword(oldValue);

            System.out.println(
                    "\n  Unable to save password.");
        }

        pause();
    }

    // Delete Mechanic Account
    private boolean deleteAccount() {

        System.out.println("\n============================================================");
        System.out.println("                     DELETE ACCOUNT");
        System.out.println("============================================================");

        System.out.println("\n  WARNING: This action cannot be undone!");
        System.out.println("  Your mechanic account will be deactivated.");
        System.out.println("  Existing service records will be preserved.");

        System.out.print("\n  Enter Your Password: ");
        String password = scanner.nextLine();

        if (!mechanic.getPassword().equals(password)) {

            System.out.println("\n  Incorrect password.");
            pause();
            return false;
        }

        System.out.print(
                "\n  Are you sure you want to deactivate your account? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\n  Account deactivation cancelled.");
            pause();
            return false;
        }

        if (mechanicManager.deactivateMechanic(
                mechanic.getMechanicId())) {

            mechanic.setActive(false);

            System.out.println(
                    "\n  Your account has been deactivated successfully!");

            pause();

            return true;

        } else {

            System.out.println(
                    "\n  Unable to deactivate your account.");

            pause();

            return false;
        }
    }

    // Save changes and restore old value if database update fails
    private void saveChanges(String oldValue, String field) {

        if (mechanicManager.updateMechanic(mechanic)) {

            System.out.println(
                    "\n  " + field.replace("_", " ")
                            + " updated successfully!");

        } else {

            if (field.equals("FIRST_NAME")) {
                mechanic.setFirstName(oldValue);
            } else {
                mechanic.setLastName(oldValue);
            }

            System.out.println(
                    "\n  Unable to save changes.");
        }

        pause();
    }

    // Validate Name
    private String getValidName(
            String message, String fieldName) {

        while (true) {

            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {

                InputValidator.validateName(input, fieldName);
                return input;

            } catch (InvalidInputException e) {

                System.out.println("  " + e.getMessage());
            }
        }
    }

    // Pause Screen
    private void pause() {

        System.out.print(
                "\n  Press ENTER to continue...");
        scanner.nextLine();
    }
}