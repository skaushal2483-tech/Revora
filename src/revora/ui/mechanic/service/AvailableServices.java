package revora.ui.mechanic.service;

import java.util.ArrayList;
import java.util.Scanner;

import revora.model.Mechanic;
import revora.model.ServiceRequest;
import revora.model.Vehicle;

import revora.manager.ServiceManager;
import revora.manager.VehicleManager;

public class AvailableServices {

    private Scanner scanner;
    private Mechanic mechanic;
    private ServiceManager serviceManager;
    private VehicleManager vehicleManager;

    public AvailableServices(
            Scanner scanner,
            Mechanic mechanic,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.serviceManager = serviceManager;
        this.vehicleManager = new VehicleManager();
    }

    // Main Available Services Screen
    public void displayAvailableServices() {

        while (true) {

            ArrayList<ServiceRequest> requests = serviceManager.getAvailableRequests();

            ArrayList<ServiceRequest> matchingRequests = new ArrayList<>();

            requests.forEach(request -> {

                if (request.getServiceCategory().name()
                        .equals(mechanic.getSpecialization().name())) {

                    matchingRequests.add(request);
                }
            });

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                 AVAILABLE SERVICE REQUESTS");
            System.out.println("============================================================");
            System.out.println("  YOUR SPECIALIZATION : "
                    + mechanic.getSpecialization());
            System.out.println("============================================================");

            if (matchingRequests.isEmpty()) {

                System.out.println("\n  No matching service requests available.");

                System.out.println("\n  1. Refresh");
                System.out.println("  2. Back to Dashboard");
                System.out.print("\n  Enter your choice: ");

                String choice = scanner.nextLine().trim();

                if (choice.equals("2")) {
                    return;
                }

                if (!choice.equals("1")) {
                    System.out.println("\n  Invalid choice!");
                    pause();
                }

                continue;
            }

            for (int i = 0; i < matchingRequests.size(); i++) {

                ServiceRequest request = matchingRequests.get(i);

                System.out.println("\n  REQUEST " + (i + 1));
                System.out.println("  ----------------------------------------------------------");
                System.out.println("  Request ID     : " + request.getRequestId());
                System.out.println("  Vehicle ID     : " + request.getVehicleId());
                System.out.println("  Service        : " + request.getServiceCategory());
                System.out.println("  Description    : " + request.getDescription());
                System.out.println("  Preferred Date : " + request.getPreferredDate());
                System.out.println("  Status         : " + request.getStatus());
            }

            System.out.println("\n============================================================");
            System.out.println("  1. View Request Details");
            System.out.println("  2. Refresh Requests");
            System.out.println("  3. Back to Dashboard");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    viewRequestDetails(matchingRequests);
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

    // View Individual Request
    private void viewRequestDetails(
            ArrayList<ServiceRequest> requests) {

        System.out.print("\n  Enter Request Number: ");

        try {

            int number = Integer.parseInt(scanner.nextLine());

            if (number < 1 || number > requests.size()) {

                System.out.println("\n  Invalid request number!");
                pause();
                return;
            }

            ServiceRequest request = requests.get(number - 1);

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                 SERVICE REQUEST DETAILS");
            System.out.println("============================================================");

            System.out.println("  Request ID     : " + request.getRequestId());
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
            System.out.println("  1. Accept Request");
            System.out.println("  2. Back");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {

                acceptRequest(request);

            } else if (!choice.equals("2")) {

                System.out.println("\n  Invalid choice!");
                pause();
            }

        } catch (NumberFormatException e) {

            System.out.println("\n  Please enter a valid number.");
            pause();
        }
    }

    // Accept Service Request
    private void acceptRequest(ServiceRequest request) {

        System.out.print(
                "\n  Are you sure you want to accept this request? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\n  Request acceptance cancelled.");
            pause();
            return;
        }

        boolean accepted = serviceManager.acceptRequest(
                request.getRequestId(),
                mechanic.getMechanicId());

        if (accepted) {

            System.out.println(
                    "\n  Service request accepted successfully!");

            System.out.println("  Request ID : " + request.getRequestId());

        } else {

            System.out.println(
                    "\n  Unable to accept this request.");

            System.out.println(
                    "  It may have already been accepted by another mechanic.");
        }

        pause();
    }

    // Pause Screen
    private void pause() {

        System.out.print("\n  Press ENTER to continue...");
        scanner.nextLine();
    }
}