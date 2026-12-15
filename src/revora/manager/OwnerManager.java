package revora.manager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.model.Owner;
import revora.utility.DBConnection;

public class OwnerManager {

    public OwnerManager() {
    }

    // Generate Owner ID
    public String generateOwnerId() {

        String sql = "SELECT MAX(CAST(SUBSTRING(owner_id, 4) "
                   + "AS UNSIGNED)) FROM owner "
                   + "WHERE owner_id LIKE 'OWN%'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int nextId = result.getInt(1) + 1;

                    if (result.wasNull()) {
                        nextId = 1001;
                    }

                    return "OWN" + nextId;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating owner ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Owner
    public boolean addOwner(Owner owner) {

        String sql = "INSERT INTO owner "
                   + "(owner_id, first_name, last_name, email, "
                   + "phone_number, city, pin_code, password, active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, owner.getOwnerId());
                statement.setString(2, owner.getFirstName());
                statement.setString(3, owner.getLastName());
                statement.setString(4, owner.getEmail());
                statement.setString(5, owner.getPhoneNumber());
                statement.setString(6, owner.getCity());
                statement.setString(7, owner.getPinCode());
                statement.setString(8, owner.getPassword());
                statement.setBoolean(9, owner.isActive());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding owner: " + e.getMessage());
            return false;
        }
    }

    // Update Owner
    public boolean updateOwner(Owner owner) {

        String sql = "UPDATE owner SET first_name = ?, "
                   + "last_name = ?, phone_number = ?, city = ?, "
                   + "pin_code = ?, password = ?, active = ? "
                   + "WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, owner.getFirstName());
                statement.setString(2, owner.getLastName());
                statement.setString(3, owner.getPhoneNumber());
                statement.setString(4, owner.getCity());
                statement.setString(5, owner.getPinCode());
                statement.setString(6, owner.getPassword());
                statement.setBoolean(7, owner.isActive());
                statement.setString(8, owner.getOwnerId());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating owner: " + e.getMessage());
            return false;
        }
    }

    // Delete Owner And All Associated Data
    public boolean deleteOwner(String ownerId) {

        String deleteFuel =
                "DELETE FROM fuel_record WHERE vehicle_id IN "
              + "(SELECT vehicle_id FROM vehicle WHERE owner_id = ?)";

        String deleteOdometer =
                "DELETE FROM odometer_record WHERE vehicle_id IN "
              + "(SELECT vehicle_id FROM vehicle WHERE owner_id = ?)";

        String deleteServiceByVehicle =
                "DELETE FROM service_request WHERE vehicle_id IN "
              + "(SELECT vehicle_id FROM vehicle WHERE owner_id = ?)";

        String deleteServiceByOwner =
                "DELETE FROM service_request WHERE owner_id = ?";

        String deleteVehicles =
                "DELETE FROM vehicle WHERE owner_id = ?";

        String deleteOwner =
                "DELETE FROM owner WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteFuel)) {

                    statement.setString(1, ownerId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteOdometer)) {

                    statement.setString(1, ownerId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteServiceByVehicle)) {

                    statement.setString(1, ownerId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteServiceByOwner)) {

                    statement.setString(1, ownerId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteVehicles)) {

                    statement.setString(1, ownerId);
                    statement.executeUpdate();
                }

                int rowsDeleted;

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteOwner)) {

                    statement.setString(1, ownerId);
                    rowsDeleted = statement.executeUpdate();
                }

                connection.commit();

                return rowsDeleted > 0;

            } catch (SQLException e) {

                connection.rollback();

                System.out.println(
                        "Error deleting owner data: " + e.getMessage());

                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error deleting owner: " + e.getMessage());
            return false;
        }
    }

    // Find Owner By Email
    public Owner findOwnerByEmail(String email) {

        String sql = "SELECT * FROM owner WHERE email = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractOwner(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding owner by email: "
                    + e.getMessage());
        }

        return null;
    }

    // Find Owner By Phone
    public Owner findOwnerByPhone(String phoneNumber) {

        String sql = "SELECT * FROM owner WHERE phone_number = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, phoneNumber);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractOwner(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding owner by phone: "
                    + e.getMessage());
        }

        return null;
    }

    // Get All Owners
    public ArrayList<Owner> getAllOwners() {

        ArrayList<Owner> owners = new ArrayList<>();

        String sql = "SELECT * FROM owner";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return owners;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    owners.add(extractOwner(result));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving owners: "
                    + e.getMessage());
        }

        return owners;
    }

    // Get Total Owners
    public int getTotalOwners() {

        String sql = "SELECT COUNT(*) FROM owner";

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
            System.out.println("Error counting owners: "
                    + e.getMessage());
        }

        return 0;
    }

    // Convert ResultSet Into Owner Object
    private Owner extractOwner(ResultSet result)
            throws SQLException {

        Owner owner = new Owner(
                result.getString("owner_id"),
                result.getString("first_name"),
                result.getString("last_name"),
                result.getString("email"),
                result.getString("phone_number"),
                result.getString("city"),
                result.getString("pin_code"),
                result.getString("password")
        );

        owner.setActive(result.getBoolean("active"));

        return owner;
    }
}