package revora.ui.mechanic.service;

import java.util.ArrayList;
import java.util.Scanner;

import revora.model.Mechanic;
import revora.model.ServiceRequest;
import revora.model.Vehicle;

import revora.manager.ServiceManager;
import revora.manager.VehicleManager;

public class MechanicServiceHistory {

    private Scanner scanner;
    private Mechanic mechanic;
    private ServiceManager serviceManager;
    private VehicleManager vehicleManager;

    public MechanicServiceHistory(
            Scanner scanner,
            Mechanic mechanic,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.serviceManager = serviceManager;
        this.vehicleManager = new VehicleManager();
    }

    // Main Service History Screen
    public void displayServiceHistory() {

        while (true) {

            ArrayList<ServiceRequest> requests =
                    serviceManager.getMechanicServiceHistory(
                            mechanic.getMechanicId());

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                  MY SERVICE HISTORY");
            System.out.println("============================================================");

            if (requests.isEmpty()) {

                System.out.println("\n  No completed services found.");

            } else {

                System.out.println("\n  TOTAL COMPLETED SERVICES: "
                        + requests.size());

                for (int i = 0; i < requests.size(); i++) {

                    ServiceRequest request = requests.get(i);

                    System.out.println("\n  SERVICE " + (i + 1));
                    System.out.println("  ----------------------------------------------------------");
                    System.out.println("  Request ID : " + request.getRequestId());
                    System.out.println("  Vehicle ID : " + request.getVehicleId());
                    System.out.println("  Category   : " + request.getServiceCategory());
                    System.out.println("  Date       : " + request.getPreferredDate());
                    System.out.println("  Status     : " + request.getStatus());
                }
            }

            System.out.println("\n============================================================");
            System.out.println("  1. View Service Details");
            System.out.println("  2. Refresh History");
            System.out.println("  3. Back to Dashboard");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    if (!requests.isEmpty()) {
                        viewServiceDetails(requests);
                    } else {
                        System.out.println("\n  No service details available.");
                        pause();
                    }
                    break;

                case "2":
                    break;

                case "3":
                    return;

                default:
                    System.out.println("\n  Invalid choice!");
                    pause();
            }
        }
    }

    // View Completed Service Details
    private void viewServiceDetails(
            ArrayList<ServiceRequest> requests) {

        System.out.print("\n  Enter Service Number: ");

        try {

            int number = Integer.parseInt(scanner.nextLine());

            if (number < 1 || number > requests.size()) {

                System.out.println("\n  Invalid service number!");
                pause();
                return;
            }

            ServiceRequest request = requests.get(number - 1);

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                 COMPLETED SERVICE DETAILS");
            System.out.println("============================================================");

            System.out.println("  Request ID     : " + request.getRequestId());
            System.out.println("  Vehicle ID     : " + request.getVehicleId());
            System.out.println("  Service        : " + request.getServiceCategory());
            System.out.println("  Description    : " + request.getDescription());
            System.out.println("  Preferred Date : " + request.getPreferredDate());
            System.out.println("  Status         : " + request.getStatus());

            Vehicle vehicle = vehicleManager.findVehicleById(
                    request.getVehicleId());

            if (vehicle != null) {
                vehicle.displayVehicleDetails();
            } else {
                System.out.println("\n  Vehicle details unavailable.");
            }

            System.out.println("\n============================================================");

        } catch (NumberFormatException e) {

            System.out.println("\n  Please enter a valid number.");
        }

        pause();
    }

    // Pause Screen
    private void pause() {

        System.out.print("\n  Press ENTER to continue...");
        scanner.nextLine();
    }
}