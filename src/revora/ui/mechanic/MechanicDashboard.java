package revora.ui.mechanic;

import java.util.Scanner;

import revora.model.Mechanic;
import revora.manager.MechanicManager;
import revora.manager.ServiceManager;
import revora.ui.mechanic.profile.MechanicProfile;
import revora.ui.mechanic.service.AvailableServices;
import revora.ui.mechanic.service.MyAssignedServices;
import revora.ui.mechanic.service.MechanicServiceHistory;
import revora.ui.mechanic.MechanicSummary;

public class MechanicDashboard {

    private Scanner scanner;
    private Mechanic mechanic;
    private MechanicManager mechanicManager;
    private ServiceManager serviceManager;

    public MechanicDashboard(
            Scanner scanner,
            Mechanic mechanic,
            MechanicManager mechanicManager,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.mechanicManager = mechanicManager;
        this.serviceManager = serviceManager;
    }

    public void displayDashboard() {

        int choice = 0;

        do {

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                    MECHANIC DASHBOARD");
            System.out.println("============================================================");
            System.out.println("   Welcome, " + mechanic.getFirstName()
                    + " " + mechanic.getLastName() + "!");
            System.out.println("   Mechanic ID: " + mechanic.getMechanicId());
            System.out.println("   Specialization: "
                    + mechanic.getSpecialization());
            System.out.println("============================================================");
            System.out.println("   1. My Profile");
            System.out.println("   2. Available Service Requests");
            System.out.println("   3. My Assigned Services");
            System.out.println("   4. Service History");
            System.out.println("   5. Mechanic Summary");
            System.out.println("   6. Logout");
            System.out.println("============================================================");

            System.out.print("\n   Enter your choice: ");

            try {

                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1:

                        MechanicProfile profile = new MechanicProfile(
                                scanner,
                                mechanic,
                                mechanicManager);

                        profile.displayProfile();

                        if (!mechanic.isActive()) {
                            return;
                        }

                        break;

                    case 2:
                        AvailableServices availableServices = new AvailableServices(
                                scanner,
                                mechanic,
                                serviceManager);

                        availableServices.displayAvailableServices();
                        break;

                    case 3:
                        MyAssignedServices assignedServices = new MyAssignedServices(
                                scanner,
                                mechanic,
                                serviceManager);

                        assignedServices.displayAssignedServices();
                        break;

                    case 4:
                        MechanicServiceHistory history = new MechanicServiceHistory(
                                scanner,
                                mechanic,
                                serviceManager);

                        history.displayServiceHistory();
                        break;

                    case 5:

                        MechanicSummary summary = new MechanicSummary(
                                scanner,
                                mechanic,
                                serviceManager);

                        summary.displaySummary();

                        break;

                    case 6:
                        System.out.println(
                                "\n   Logging out of REVORA...");
                        System.out.println(
                                "   Thank you for your service!");
                        break;

                    default:
                        System.out.println(
                                "\n   Invalid choice! Please try again.");
                        pause();
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "\n   Invalid input! Enter a numeric choice.");
                pause();
            }

        } while (choice != 6);
    }

    private void pause() {

        System.out.print("\n   Press ENTER to continue...");
        scanner.nextLine();
    }
}