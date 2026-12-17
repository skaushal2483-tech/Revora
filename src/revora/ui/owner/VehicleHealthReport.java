package revora.ui.owner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

import revora.enums.ServiceStatus;

import revora.manager.FuelManager;
import revora.manager.OdometerManager;
import revora.manager.ServiceManager;
import revora.manager.VehicleManager;

import revora.model.FuelRecord;
import revora.model.OdometerRecord;
import revora.model.Owner;
import revora.model.ServiceRequest;
import revora.model.Vehicle;

public class VehicleHealthReport {

    private Scanner scanner;
    private Owner owner;

    private VehicleManager vehicleManager;
    private ServiceManager serviceManager;
    private OdometerManager odometerManager;
    private FuelManager fuelManager;

    public VehicleHealthReport(
            Scanner scanner,
            Owner owner,
            VehicleManager vehicleManager,
            ServiceManager serviceManager,
            OdometerManager odometerManager,
            FuelManager fuelManager) {

        this.scanner = scanner;
        this.owner = owner;
        this.vehicleManager = vehicleManager;
        this.serviceManager = serviceManager;
        this.odometerManager = odometerManager;
        this.fuelManager = fuelManager;
    }

    public void displayReport() {

        ArrayList<Vehicle> vehicles =
                vehicleManager.getVehiclesByOwner(owner.getOwnerId());

        System.out.println("\n============================================================");
        System.out.println("                    VEHICLE HEALTH REPORT");
        System.out.println("============================================================");

        if (vehicles.isEmpty()) {

            System.out.println("\n   No vehicles found in your garage.");
            pause();
            return;
        }

        System.out.println("\n   SELECT A VEHICLE");

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            System.out.println("   " + (i + 1) + ". "
                    + vehicle.getRegistrationNumber() + " - "
                    + vehicle.getBrand() + " " + vehicle.getModel());
        }

        System.out.println("   0. Back");

        System.out.print("\n   Enter your choice: ");

        int choice;

        try {
            choice = Integer.parseInt(scanner.nextLine());

        } catch (NumberFormatException e) {

            System.out.println("\n   Invalid input. Please enter a number.");
            pause();
            return;
        }

        if (choice == 0) {
            return;
        }

        if (choice < 1 || choice > vehicles.size()) {

            System.out.println("\n   Invalid vehicle selection.");
            pause();
            return;
        }

        Vehicle selectedVehicle = vehicles.get(choice - 1);

        generateReport(selectedVehicle);
    }

    private void generateReport(Vehicle vehicle) {

        // Result holders for the three threads.

        @SuppressWarnings("unchecked")
        ArrayList<OdometerRecord>[] odometerRecords = new ArrayList[1];

        @SuppressWarnings("unchecked")
        ArrayList<FuelRecord>[] fuelRecords = new ArrayList[1];

        @SuppressWarnings("unchecked")
        ArrayList<ServiceRequest>[] serviceRequests = new ArrayList[1];

        double[] latestOdometer = {-1};

        double[] totalFuel = {0};

        double[] totalFuelExpense = {0};


        // THREAD 1: Fetch Odometer Information

        Thread odometerThread = new Thread(() -> {

            odometerRecords[0] =
                    odometerManager.getRecordsByVehicle(
                            vehicle.getVehicleId());

            latestOdometer[0] =
                    odometerManager.getLatestReading(
                            vehicle.getVehicleId());

        });


        // THREAD 2: Fetch Fuel Information

        Thread fuelThread = new Thread(() -> {

            fuelRecords[0] =
                    fuelManager.getRecordsByVehicle(
                            vehicle.getVehicleId());

            totalFuel[0] =
                    fuelManager.getTotalFuelConsumed(
                            vehicle.getVehicleId());

            totalFuelExpense[0] =
                    fuelManager.getTotalFuelExpense(
                            vehicle.getVehicleId());

        });


        // THREAD 3: Fetch Service Information

        Thread serviceThread = new Thread(() -> {

            serviceRequests[0] =
                    serviceManager.getRequestsByOwner(
                            owner.getOwnerId());

        });


        // Start all three threads.

        odometerThread.start();
        fuelThread.start();
        serviceThread.start();


        // Wait for all threads to finish.

        try {

            odometerThread.join();
            fuelThread.join();
            serviceThread.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "\n   Unable to generate vehicle health report.");

            pause();
            return;
        }


        // Retrieve the results.

        ArrayList<OdometerRecord> odometerData = odometerRecords[0];

        ArrayList<FuelRecord> fuelData = fuelRecords[0];

        ArrayList<ServiceRequest> serviceData = serviceRequests[0];


        if (odometerData == null) {
            odometerData = new ArrayList<>();
        }

        if (fuelData == null) {
            fuelData = new ArrayList<>();
        }

        if (serviceData == null) {
            serviceData = new ArrayList<>();
        }


        // Use vehicle's current odometer if no reading exists.

        if (latestOdometer[0] < 0) {
            latestOdometer[0] = vehicle.getCurrentOdometer();
        }


        // SERVICE STATISTICS

        int totalServices = 0;

        int pending = 0;
        int accepted = 0;
        int rejected = 0;
        int inProgress = 0;
        int completed = 0;
        int cancelled = 0;

        LocalDate lastCompletedServiceDate = null;


        for (ServiceRequest request : serviceData) {

            if (vehicle.getVehicleId().equals(request.getVehicleId())) {

                totalServices++;

                if (request.getStatus() == ServiceStatus.PENDING) {

                    pending++;

                } else if (request.getStatus() == ServiceStatus.ACCEPTED) {

                    accepted++;

                } else if (request.getStatus() == ServiceStatus.REJECTED) {

                    rejected++;

                } else if (request.getStatus() == ServiceStatus.IN_PROGRESS) {

                    inProgress++;

                } else if (request.getStatus() == ServiceStatus.COMPLETED) {

                    completed++;

                    if (request.getPreferredDate() != null
                            && (lastCompletedServiceDate == null
                            || request.getPreferredDate().isAfter(
                                    lastCompletedServiceDate))) {

                        lastCompletedServiceDate =
                                request.getPreferredDate();
                    }

                } else if (request.getStatus() == ServiceStatus.CANCELLED) {

                    cancelled++;
                }
            }
        }


        // FUEL EFFICIENCY CALCULATION

        fuelData.sort((r1, r2) ->
                r1.getRefillDate().compareTo(r2.getRefillDate()));

        double totalDistance = 0;

        double fuelUsedForEfficiency = 0;

        int validIntervals = 0;


        for (int i = 1; i < fuelData.size(); i++) {

            FuelRecord previous = fuelData.get(i - 1);

            FuelRecord current = fuelData.get(i);

            double distance =
                    current.getOdometerReading()
                    - previous.getOdometerReading();

            if (distance > 0
                    && current.getRefillDate() != null
                    && previous.getRefillDate() != null
                    && current.getRefillDate().isAfter(
                            previous.getRefillDate())) {

                totalDistance += distance;

                fuelUsedForEfficiency += current.getFuelQuantity();

                validIntervals++;
            }
        }


        // DISPLAY VEHICLE HEALTH REPORT

        System.out.println("\n============================================================");
        System.out.println("                    VEHICLE HEALTH REPORT");
        System.out.println("============================================================");


        // VEHICLE INFORMATION

        System.out.println("\n   VEHICLE INFORMATION");
        System.out.println("   --------------------------------------------------------");

        System.out.println("   Registration Number : "
                + vehicle.getRegistrationNumber());

        System.out.println("   Vehicle             : "
                + vehicle.getBrand() + " " + vehicle.getModel());

        System.out.println("   Vehicle Type        : "
                + vehicle.getVehicleType());

        System.out.println("   Manufacturing Year  : "
                + vehicle.getManufacturingYear());

        System.out.println("   Fuel Type           : "
                + vehicle.getFuelType());


        // MILEAGE OVERVIEW

        System.out.println("\n   MILEAGE OVERVIEW");
        System.out.println("   --------------------------------------------------------");

        if (latestOdometer[0] > 0) {

            System.out.printf(
                    "   Latest Odometer Reading : %.2f KM%n",
                    latestOdometer[0]);

        } else {

            System.out.println(
                    "   Latest Odometer Reading : Not recorded");
        }

        System.out.println("   Odometer Entries        : "
                + odometerData.size());


        // FUEL OVERVIEW

        System.out.println("\n   FUEL OVERVIEW");
        System.out.println("   --------------------------------------------------------");

        System.out.printf(
                "   Total Fuel Recorded     : %.2f Litres%n",
                totalFuel[0]);

        System.out.printf(
                "   Total Fuel Expense      : Rs. %.2f%n",
                totalFuelExpense[0]);

        System.out.println("   Total Refills           : "
                + fuelData.size());


        if (totalFuel[0] > 0) {

            System.out.printf(
                    "   Average Price/Litre     : Rs. %.2f%n",
                    totalFuelExpense[0] / totalFuel[0]);

        } else {

            System.out.println(
                    "   Average Price/Litre     : Not available");
        }


        if (validIntervals > 0 && fuelUsedForEfficiency > 0) {

            System.out.printf(
                    "   Estimated Fuel Efficiency: %.2f KM/L%n",
                    totalDistance / fuelUsedForEfficiency);

        } else {

            System.out.println(
                    "   Estimated Fuel Efficiency: Insufficient records");
        }


        // SERVICE OVERVIEW

        System.out.println("\n   SERVICE OVERVIEW");
        System.out.println("   --------------------------------------------------------");

        System.out.println("   Total Service Requests : " + totalServices);

        System.out.println("   Pending                : " + pending);

        System.out.println("   Accepted               : " + accepted);

        System.out.println("   Rejected               : " + rejected);

        System.out.println("   In Progress            : " + inProgress);

        System.out.println("   Completed              : " + completed);

        System.out.println("   Cancelled              : " + cancelled);


        if (lastCompletedServiceDate != null) {

            System.out.println(
                    "   Latest Completed Service Date : "
                    + lastCompletedServiceDate);

        } else {

            System.out.println(
                    "   Latest Completed Service Date : No completed service");
        }


        System.out.println("\n============================================================");

        System.out.println(
                "   Note: Fuel efficiency is an estimate based on recorded");

        System.out.println(
                "   fuel entries. Accuracy depends on the readings entered.");

        System.out.println("============================================================");

        pause();
    }


    private void pause() {

        System.out.print("\n   Press ENTER to return...");
        scanner.nextLine();
    }
}