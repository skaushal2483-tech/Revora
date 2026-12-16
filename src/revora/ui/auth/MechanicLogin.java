package revora.ui.auth;

import java.util.Scanner;

import revora.model.Mechanic;
import revora.manager.MechanicManager;

public class MechanicLogin {

    private Scanner scanner;
    private MechanicManager mechanicManager;

    public MechanicLogin(Scanner scanner, MechanicManager mechanicManager) {
        this.scanner = scanner;
        this.mechanicManager = mechanicManager;
    }

    public Mechanic loginMechanic() {

        while (true) {

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                     MECHANIC LOGIN");
            System.out.println("============================================================");
            System.out.println("   Enter 0 at any time to return to the previous menu.");
            System.out.println();

            System.out.print("   Email: ");
            String email = scanner.nextLine().trim().toLowerCase();

            if (email.equals("0")) {
                return null;
            }

            System.out.print("   Password: ");
            String password = scanner.nextLine();

            if (password.equals("0")) {
                return null;
            }

            Mechanic mechanic =
                    mechanicManager.findMechanicByEmail(email);

            if (mechanic != null
                    && mechanic.getPassword().equals(password)
                    && mechanic.isActive()) {

                System.out.println();
                System.out.println("============================================================");
                System.out.println("                     ACCESS GRANTED!");
                System.out.println("============================================================");
                System.out.println("   WELCOME BACK TO REVORA, "
                        + mechanic.getFirstName().toUpperCase() + "!");
                System.out.println("   YOUR SPECIALIZATION: "
                        + mechanic.getSpecialization());
                System.out.println("============================================================");

                System.out.print("\n   Press ENTER to continue...");
                scanner.nextLine();

                return mechanic;

            } else {

                System.out.println();
                System.out.println("   INVALID EMAIL OR PASSWORD.");
                System.out.println("   PLEASE TRY AGAIN.");
                System.out.println();

                System.out.print("   Press ENTER to continue...");
                scanner.nextLine();
            }
        }
    }
}