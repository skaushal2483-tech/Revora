package revora.ui.mechanic.service;

import java.util.ArrayList;
import java.util.Scanner;

import revora.model.Mechanic;
import revora.model.ServiceRequest;
import revora.model.Vehicle;

import revora.enums.ServiceStatus;

import revora.manager.ServiceManager;
import revora.manager.VehicleManager;

public class MyAssignedServices {

    private Scanner scanner;
    private Mechanic mechanic;
    private ServiceManager serviceManager;
    private VehicleManager vehicleManager;

    public MyAssignedServices(
            Scanner scanner,
            Mechanic mechanic,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.serviceManager = serviceManager;
        this.vehicleManager = new VehicleManager();
    }

    // Main Assigned Services Screen
    public void displayAssignedServices() {

        while (true) {

            ArrayList<ServiceRequest> requests =
                    serviceManager.getAssignedRequests(
                            mechanic.getMechanicId());

            System.out.println();
            System.out.println("============================================================");
            System.out.println("                   MY ASSIGNED SERVICES");
            System.out.println("============================================================");

            if (requests.isEmpty()) {

                System.out.println("\n  No active assigned services.");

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

            for (int i = 0; i < requests.size(); i++) {

                ServiceRequest request = requests.get(i);

                System.out.println("\n  REQUEST " + (i + 1));
                System.out.println("  ----------------------------------------------------------");
                System.out.println("  Request ID : " + request.getRequestId());
                System.out.println("  Vehicle ID : " + request.getVehicleId());
                System.out.println("  Service    : " + request.getServiceCategory());
                System.out.println("  Date       : " + request.getPreferredDate());
                System.out.println("  Status     : " + request.getStatus());
            }

            System.out.println("\n============================================================");
            System.out.println("  1. View Request Details");
            System.out.println("  2. Refresh");
            System.out.println("  3. Back to Dashboard");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    viewRequestDetails(requests);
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

    // View Individual Assigned Request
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
            System.out.println("                ASSIGNED SERVICE DETAILS");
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

            if (request.getStatus() == ServiceStatus.ACCEPTED) {

                System.out.println("  1. Start Service");

            } else if (request.getStatus() == ServiceStatus.IN_PROGRESS) {

                System.out.println("  1. Complete Service");
            }

            System.out.println("  2. Back");
            System.out.println("============================================================");

            System.out.print("  Enter your choice: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                updateServiceStatus(request);
            } else if (!choice.equals("2")) {
                System.out.println("\n  Invalid choice!");
                pause();
            }

        } catch (NumberFormatException e) {

            System.out.println("\n  Please enter a valid number.");
            pause();
        }
    }

    // Update Service Progress
    private void updateServiceStatus(ServiceRequest request) {

        ServiceStatus currentStatus = request.getStatus();
        ServiceStatus newStatus;

        if (currentStatus == ServiceStatus.ACCEPTED) {

            newStatus = ServiceStatus.IN_PROGRESS;

        } else if (currentStatus == ServiceStatus.IN_PROGRESS) {

            newStatus = ServiceStatus.COMPLETED;

        } else {
            return;
        }

        System.out.print(
                "\n  Confirm status update to "
                        + newStatus + "? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\n  Status update cancelled.");
            pause();
            return;
        }

        boolean updated =
                serviceManager.updateAssignedRequestStatus(
                        request.getRequestId(),
                        mechanic.getMechanicId(),
                        currentStatus,
                        newStatus);

        if (updated) {

            request.setStatus(newStatus);

            System.out.println(
                    "\n  Service status updated successfully!");

            System.out.println("  New Status : " + newStatus);

        } else {

            System.out.println(
                    "\n  Unable to update service status.");

            System.out.println(
                    "  The request may have been modified already.");
        }

        pause();
    }

    // Pause Screen
    private void pause() {

        System.out.print("\n  Press ENTER to continue...");
        scanner.nextLine();
    }
}