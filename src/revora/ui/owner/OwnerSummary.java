package revora.ui.owner;

import java.util.ArrayList;
import java.util.Scanner;

import revora.model.Owner;
import revora.model.ServiceRequest;

import revora.manager.VehicleManager;
import revora.manager.ServiceManager;

import revora.enums.ServiceStatus;

public class OwnerSummary {

    private Scanner scanner;
    private Owner owner;
    private VehicleManager vehicleManager;
    private ServiceManager serviceManager;

    public OwnerSummary(
            Scanner scanner,
            Owner owner,
            VehicleManager vehicleManager,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.owner = owner;
        this.vehicleManager = vehicleManager;
        this.serviceManager = serviceManager;
    }

    public void displaySummary() {

        int[] vehicleCount = { 0 };

        int[] totalRequests = { 0 };
        int[] pending = { 0 };
        int[] accepted = { 0 };
        int[] rejected = { 0 };
        int[] inProgress = { 0 };
        int[] completed = { 0 };
        int[] cancelled = { 0 };

        // Thread 1: Fetch vehicle count
        Thread vehicleThread = new Thread(() -> {

            vehicleCount[0] = vehicleManager.getVehicleCount(owner.getOwnerId());

        });

        // Thread 2: Fetch service statistics
        Thread serviceThread = new Thread(() -> {

            ArrayList<ServiceRequest> requests = serviceManager.getRequestsByOwner(owner.getOwnerId());

            totalRequests[0] = requests.size();

            for (ServiceRequest request : requests) {

                if (request.getStatus() == ServiceStatus.PENDING) {
                    pending[0]++;
                } else if (request.getStatus() == ServiceStatus.ACCEPTED) {
                    accepted[0]++;
                } else if (request.getStatus() == ServiceStatus.REJECTED) {
                    rejected[0]++;
                } else if (request.getStatus() == ServiceStatus.IN_PROGRESS) {
                    inProgress[0]++;
                } else if (request.getStatus() == ServiceStatus.COMPLETED) {
                    completed[0]++;
                } else if (request.getStatus() == ServiceStatus.CANCELLED) {
                    cancelled[0]++;
                }
            }

        });

        // Start both threads
        vehicleThread.start();
        serviceThread.start();

        // Wait for both threads to finish
        try {

            vehicleThread.join();
            serviceThread.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Unable to load owner summary.");
            return;
        }

        // Display summary
        System.out.println();
        System.out.println("============================================================");
        System.out.println("                     OWNER SUMMARY");
        System.out.println("============================================================");

        System.out.println("\n   PERSONAL INFORMATION");
        System.out.println("   Owner ID       : " + owner.getOwnerId());
        System.out.println("   Name           : " + owner.getFirstName());
        System.out.println("   Email          : " + owner.getEmail());

        System.out.println("\n   VEHICLE OVERVIEW");
        System.out.println("   Total Vehicles : " + vehicleCount[0]);

        System.out.println("\n   SERVICE OVERVIEW");
        System.out.println("   Total Requests : " + totalRequests[0]);
        System.out.println("   Pending        : " + pending[0]);
        System.out.println("   Accepted       : " + accepted[0]);
        System.out.println("   Rejected       : " + rejected[0]);
        System.out.println("   In Progress    : " + inProgress[0]);
        System.out.println("   Completed      : " + completed[0]);
        System.out.println("   Cancelled      : " + cancelled[0]);

        System.out.println("\n============================================================");

        System.out.print("\n   Press ENTER to return to dashboard...");
        scanner.nextLine();
    }
}