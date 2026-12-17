package revora.manager;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.model.FuelRecord;
import revora.utility.DBConnection;

public class FuelManager {

    public FuelManager() {
    }

    // Generate Unique Fuel Record ID
    public String generateRecordId() {

        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(record_id, 5) "
                   + "AS UNSIGNED)), 1000) + 1 FROM fuel_record "
                   + "WHERE record_id LIKE 'FUEL%'";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return null;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return "FUEL" + result.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error generating fuel record ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Fuel Record
    public boolean addFuelRecord(FuelRecord record) {

        String sql = "INSERT INTO fuel_record "
                   + "(record_id, vehicle_id, refill_date, odometer_reading, "
                   + "fuel_quantity, price_per_litre) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return false;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, record.getRecordId());
            statement.setString(2, record.getVehicleId());
            statement.setDate(3, Date.valueOf(record.getRefillDate()));
            statement.setDouble(4, record.getOdometerReading());
            statement.setDouble(5, record.getFuelQuantity());
            statement.setDouble(6, record.getPricePerLitre());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding fuel record: "
                    + e.getMessage());
            return false;
        }
    }

    // Find Fuel Record By ID
    public FuelRecord findRecordById(String recordId) {

        String sql = "SELECT * FROM fuel_record WHERE record_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return null;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, recordId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return extractFuelRecord(result);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding fuel record: "
                    + e.getMessage());
        }

        return null;
    }

    // Get Fuel Records By Vehicle
    public ArrayList<FuelRecord> getRecordsByVehicle(String vehicleId) {

        ArrayList<FuelRecord> vehicleRecords = new ArrayList<>();

        String sql = "SELECT * FROM fuel_record WHERE vehicle_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return vehicleRecords;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, vehicleId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    vehicleRecords.add(extractFuelRecord(result));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving fuel records: "
                    + e.getMessage());
        }

        return vehicleRecords;
    }

    // Get Total Fuel Consumed By Vehicle
    public double getTotalFuelConsumed(String vehicleId) {

        String sql = "SELECT COALESCE(SUM(fuel_quantity), 0) "
                   + "FROM fuel_record WHERE vehicle_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return 0;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, vehicleId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getDouble(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating fuel consumed: "
                    + e.getMessage());
        }

        return 0;
    }

    // Get Total Fuel Expense By Vehicle
    public double getTotalFuelExpense(String vehicleId) {

        String sql = "SELECT COALESCE(SUM(fuel_quantity * price_per_litre), 0) "
                   + "FROM fuel_record WHERE vehicle_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return 0;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, vehicleId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getDouble(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating fuel expense: "
                    + e.getMessage());
        }

        return 0;
    }

    // Remove Fuel Records By Vehicle
    public void removeRecordsByVehicle(String vehicleId) {

        String sql = "DELETE FROM fuel_record WHERE vehicle_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, vehicleId);
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error removing fuel records: "
                    + e.getMessage());
        }
    }

    // Get Total Fuel Records
    public int getTotalRecords() {

        String sql = "SELECT COUNT(*) FROM fuel_record";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return 0;
        }

        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error counting fuel records: "
                    + e.getMessage());
        }

        return 0;
    }

    // Convert Database Record Into FuelRecord Object
    private FuelRecord extractFuelRecord(ResultSet result)
            throws SQLException {

        return new FuelRecord(
                result.getString("record_id"),
                result.getString("vehicle_id"),
                result.getDate("refill_date").toLocalDate(),
                result.getDouble("odometer_reading"),
                result.getDouble("fuel_quantity"),
                result.getDouble("price_per_litre")
        );
    }
}