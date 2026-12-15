package revora.manager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.model.Vehicle;
import revora.utility.DBConnection;

public class VehicleManager {

    public VehicleManager() {
    }

    // Generate Vehicle ID
    public String generateVehicleId() {

        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(vehicle_id, 4) "
                   + "AS UNSIGNED)), 1000) + 1 FROM vehicle "
                   + "WHERE vehicle_id LIKE 'VEH%'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return "VEH" + result.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating vehicle ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Vehicle
    public boolean addVehicle(Vehicle vehicle) {

        String sql = "INSERT INTO vehicle "
                   + "(vehicle_id, owner_id, registration_number, "
                   + "vehicle_type, brand, model, manufacturing_year, "
                   + "fuel_type, current_odometer) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, vehicle.getVehicleId());
                statement.setString(2, vehicle.getOwnerId());
                statement.setString(3, vehicle.getRegistrationNumber());
                statement.setString(4, vehicle.getVehicleType());
                statement.setString(5, vehicle.getBrand());
                statement.setString(6, vehicle.getModel());
                statement.setInt(7, vehicle.getManufacturingYear());
                statement.setString(8, vehicle.getFuelType());
                statement.setInt(9, vehicle.getCurrentOdometer());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding vehicle: " + e.getMessage());
            return false;
        }
    }

    // Find Vehicle By Registration Number
    public Vehicle findVehicleByRegistration(String registrationNumber) {

        String sql =
                "SELECT * FROM vehicle WHERE registration_number = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, registrationNumber);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractVehicle(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding vehicle: " + e.getMessage());
        }

        return null;
    }

    // Find Vehicle By ID
    public Vehicle findVehicleById(String vehicleId) {

        String sql = "SELECT * FROM vehicle WHERE vehicle_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, vehicleId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractVehicle(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding vehicle: " + e.getMessage());
        }

        return null;
    }

    // Get Vehicles By Owner
    public ArrayList<Vehicle> getVehiclesByOwner(String ownerId) {

        ArrayList<Vehicle> vehicles = new ArrayList<>();

        String sql = "SELECT * FROM vehicle WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return vehicles;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, ownerId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        vehicles.add(extractVehicle(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving vehicles: "
                    + e.getMessage());
        }

        return vehicles;
    }

    // Update Vehicle
    public boolean updateVehicle(Vehicle updatedVehicle) {

        String sql = "UPDATE vehicle SET registration_number = ?, "
                   + "brand = ?, model = ?, manufacturing_year = ?, "
                   + "fuel_type = ?, current_odometer = ? "
                   + "WHERE vehicle_id = ? AND owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1,
                        updatedVehicle.getRegistrationNumber());

                statement.setString(2, updatedVehicle.getBrand());
                statement.setString(3, updatedVehicle.getModel());

                statement.setInt(4,
                        updatedVehicle.getManufacturingYear());

                statement.setString(5, updatedVehicle.getFuelType());

                statement.setInt(6,
                        updatedVehicle.getCurrentOdometer());

                statement.setString(7, updatedVehicle.getVehicleId());
                statement.setString(8, updatedVehicle.getOwnerId());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating vehicle: "
                    + e.getMessage());
            return false;
        }
    }

    // Remove Vehicle And Associated Records
    public boolean removeVehicle(String vehicleId, String ownerId) {

        String deleteFuel =
                "DELETE FROM fuel_record WHERE vehicle_id = ?";

        String deleteOdometer =
                "DELETE FROM odometer_record WHERE vehicle_id = ?";

        String deleteService =
                "DELETE FROM service_request WHERE vehicle_id = ? "
              + "AND owner_id = ?";

        String deleteVehicle =
                "DELETE FROM vehicle WHERE vehicle_id = ? AND owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteFuel)) {

                    statement.setString(1, vehicleId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteOdometer)) {

                    statement.setString(1, vehicleId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteService)) {

                    statement.setString(1, vehicleId);
                    statement.setString(2, ownerId);
                    statement.executeUpdate();
                }

                int rowsDeleted;

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteVehicle)) {

                    statement.setString(1, vehicleId);
                    statement.setString(2, ownerId);

                    rowsDeleted = statement.executeUpdate();
                }

                connection.commit();

                return rowsDeleted > 0;

            } catch (SQLException e) {

                connection.rollback();

                System.out.println("Error removing vehicle: "
                        + e.getMessage());

                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error removing vehicle: "
                    + e.getMessage());
            return false;
        }
    }

    // Remove All Vehicles By Owner
    public void removeVehiclesByOwner(String ownerId) {

        String sql = "DELETE FROM vehicle WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, ownerId);
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Error removing owner's vehicles: "
                    + e.getMessage());
        }
    }

    // Get Vehicle Count By Owner
    public int getVehicleCount(String ownerId) {

        String sql = "SELECT COUNT(*) FROM vehicle WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return 0;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, ownerId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return result.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error counting vehicles: "
                    + e.getMessage());
        }

        return 0;
    }

    // Get Total Vehicles
    public int getTotalVehicles() {

        String sql = "SELECT COUNT(*) FROM vehicle";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return 0;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error counting all vehicles: "
                    + e.getMessage());
        }

        return 0;
    }

    // Convert ResultSet Into Vehicle Object
    private Vehicle extractVehicle(ResultSet result)
            throws SQLException {

        return new Vehicle(
                result.getString("vehicle_id"),
                result.getString("owner_id"),
                result.getString("registration_number"),
                result.getString("vehicle_type"),
                result.getString("brand"),
                result.getString("model"),
                result.getInt("manufacturing_year"),
                result.getString("fuel_type"),
                result.getInt("current_odometer")
        );
    }
}