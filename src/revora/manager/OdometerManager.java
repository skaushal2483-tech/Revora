package revora.manager;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.model.OdometerRecord;
import revora.utility.DBConnection;

public class OdometerManager {

    public OdometerManager() {
    }

    // Generate Unique Odometer Record ID
    public String generateRecordId() {

        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(record_id, 4) "
                   + "AS UNSIGNED)), 1000) + 1 FROM odometer_record "
                   + "WHERE record_id LIKE 'ODO%'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return "ODO" + result.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating odometer record ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Odometer Record
    public boolean addOdometerRecord(OdometerRecord record) {

        String sql = "INSERT INTO odometer_record "
                   + "(record_id, vehicle_id, reading_date, odometer_reading) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, record.getRecordId());
                statement.setString(2, record.getVehicleId());
                statement.setDate(3,
                        Date.valueOf(record.getReadingDate()));
                statement.setDouble(4,
                        record.getOdometerReading());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding odometer record: "
                    + e.getMessage());
            return false;
        }
    }

    // Update Vehicle's Current Odometer In MySQL
    public boolean updateVehicleOdometer(
            String vehicleId, double reading) {

        String sql = "UPDATE vehicle SET current_odometer = ? "
                   + "WHERE vehicle_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, (int) Math.round(reading));
                statement.setString(2, vehicleId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating vehicle odometer: "
                    + e.getMessage());
            return false;
        }
    }

    // Find Odometer Record By ID
    public OdometerRecord findRecordById(String recordId) {

        String sql = "SELECT * FROM odometer_record WHERE record_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, recordId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractOdometerRecord(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding odometer record: "
                    + e.getMessage());
        }

        return null;
    }

    // Get Odometer Records By Vehicle
    public ArrayList<OdometerRecord> getRecordsByVehicle(
            String vehicleId) {

        ArrayList<OdometerRecord> vehicleRecords =
                new ArrayList<>();

        String sql = "SELECT * FROM odometer_record "
                   + "WHERE vehicle_id = ? ORDER BY reading_date";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return vehicleRecords;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, vehicleId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        vehicleRecords.add(
                                extractOdometerRecord(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving odometer records: "
                    + e.getMessage());
        }

        return vehicleRecords;
    }

    // Get Latest Odometer Reading
    public double getLatestReading(String vehicleId) {

        String sql = "SELECT MAX(odometer_reading) "
                   + "FROM odometer_record WHERE vehicle_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return -1;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, vehicleId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        double reading = result.getDouble(1);

                        if (result.wasNull()) {
                            return -1;
                        }

                        return reading;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving latest reading: "
                    + e.getMessage());
        }

        return -1;
    }

    // Remove Odometer Records By Vehicle
    public void removeRecordsByVehicle(String vehicleId) {

        String sql = "DELETE FROM odometer_record WHERE vehicle_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, vehicleId);
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Error removing odometer records: "
                    + e.getMessage());
        }
    }

    // Get Total Odometer Records
    public int getTotalRecords() {

        String sql = "SELECT COUNT(*) FROM odometer_record";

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
            System.out.println("Error counting odometer records: "
                    + e.getMessage());
        }

        return 0;
    }

    // Convert Database Record Into OdometerRecord Object
    private OdometerRecord extractOdometerRecord(
            ResultSet result) throws SQLException {

        return new OdometerRecord(
                result.getString("record_id"),
                result.getString("vehicle_id"),
                result.getDate("reading_date").toLocalDate(),
                result.getDouble("odometer_reading")
        );
    }
}
