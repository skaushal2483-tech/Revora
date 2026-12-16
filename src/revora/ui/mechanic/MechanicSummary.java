package revora.ui.mechanic;

import java.util.ArrayList;
import java.util.Scanner;

import revora.model.Mechanic;
import revora.model.ServiceRequest;

import revora.manager.ServiceManager;

public class MechanicSummary {

    private Scanner scanner;
    private Mechanic mechanic;
    private ServiceManager serviceManager;

    public MechanicSummary(
            Scanner scanner,
            Mechanic mechanic,
            ServiceManager serviceManager) {

        this.scanner = scanner;
        this.mechanic = mechanic;
        this.serviceManager = serviceManager;
    }

    public void displaySummary() {

        int[] activeServices = {0};
        int[] completedServices = {0};

        // Thread 1: Fetch currently assigned services
        Thread assignedThread = new Thread(() -> {

            ArrayList<ServiceRequest> requests =
                    serviceManager.getAssignedRequests(
                            mechanic.getMechanicId());

            activeServices[0] = requests.size();
        });

        // Thread 2: Fetch completed services
        Thread completedThread = new Thread(() -> {

            ArrayList<ServiceRequest> requests =
                    serviceManager.getMechanicServiceHistory(
                            mechanic.getMechanicId());

            completedServices[0] = requests.size();
        });

        assignedThread.start();
        completedThread.start();

        try {

            assignedThread.join();
            completedThread.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Unable to load mechanic summary.");
            return;
        }

        int totalAssigned =
                activeServices[0] + completedServices[0];

        System.out.println();
        System.out.println("============================================================");
        System.out.println("                    MECHANIC SUMMARY");
        System.out.println("============================================================");

        System.out.println("\n   PERSONAL INFORMATION");

        System.out.println("   Mechanic ID    : "
                + mechanic.getMechanicId());

        System.out.println("   Name           : "
                + mechanic.getFirstName() + " "
                + mechanic.getLastName());

        System.out.println("   Email          : "
                + mechanic.getEmail());

        System.out.println("   Phone Number   : "
                + mechanic.getPhoneNumber());

        System.out.println("   Specialization : "
                + mechanic.getSpecialization());

        System.out.println("\n   SERVICE OVERVIEW");

        System.out.println("   Total Assigned Services : "
                + totalAssigned);

        System.out.println("   Completed Services      : "
                + completedServices[0]);

        System.out.println("   Current Active Services : "
                + activeServices[0]);

        System.out.println("\n============================================================");

        System.out.print("\n   Press ENTER to return to dashboard...");
        scanner.nextLine();
    }
}