package revora.ui.owner;

import java.util.Scanner;
import revora.enums.ServiceCategory;

public class ServiceCostEstimator {

    private Scanner scanner;

    public ServiceCostEstimator(Scanner scanner) {
        this.scanner = scanner;
    }

    public void displayEstimator() {

        System.out.println("\n======================================");
        System.out.println("         SERVICE COST ESTIMATOR");
        System.out.println("======================================");

        ServiceCategory[] categories = ServiceCategory.values();

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". "
                    + categories[i].name().replace("_", " "));
        }

        System.out.println("0. Back");
        System.out.println("--------------------------------------");
        System.out.print("Select a service category: ");

        int choice;

        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }

        if (choice == 0) {
            return;
        }

        if (choice < 1 || choice > categories.length) {
            System.out.println("Invalid service selection.");
            return;
        }

        calculateEstimate(categories[choice - 1]);
    }

    private void calculateEstimate(ServiceCategory category) {

        double labourCost;
        double partsCost;

        switch (category) {

            case GENERAL_SERVICE:
                labourCost = 500;
                partsCost = 1000;
                break;

            case ENGINE_REPAIR:
                labourCost = 1500;
                partsCost = 3000;
                break;

            case BRAKE_SERVICE:
                labourCost = 700;
                partsCost = 1800;
                break;

            case OIL_CHANGE:
                labourCost = 300;
                partsCost = 1200;
                break;

            case TYRE_SERVICE:
                labourCost = 400;
                partsCost = 2000;
                break;

            case BATTERY_SERVICE:
                labourCost = 300;
                partsCost = 2500;
                break;

            default:
                System.out.println("Cost estimate unavailable.");
                return;
        }

        double totalCost = labourCost + partsCost;

        System.out.println("\n======================================");
        System.out.println("          ESTIMATED COST");
        System.out.println("======================================");

        System.out.println("Service Category : "
                + category.name().replace("_", " "));

        System.out.printf("Labour Charges   : Rs. %.2f%n", labourCost);
        System.out.printf("Parts Charges    : Rs. %.2f%n", partsCost);

        System.out.println("--------------------------------------");

        System.out.printf("Estimated Total  : Rs. %.2f%n", totalCost);

        System.out.println("======================================");

        System.out.println("\nNOTE:");
        System.out.println("These are approximate costs for reference.");
        System.out.println("Actual charges may vary depending on");
        System.out.println("vehicle condition and parts requirements.");

        System.out.println("\nPress ENTER to return...");
        scanner.nextLine();
    }
}