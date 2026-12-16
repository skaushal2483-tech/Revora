package revora.manager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.enums.MechanicSpecialization;
import revora.model.Mechanic;
import revora.utility.DBConnection;

public class MechanicManager {

    public MechanicManager() {
    }

    // Generate Mechanic ID
    public String generateMechanicId() {

        String sql = "SELECT MAX(CAST(SUBSTRING(mechanic_id, 4) "
                + "AS UNSIGNED)) FROM mechanic "
                + "WHERE mechanic_id LIKE 'MEC%'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int nextId = result.getInt(1) + 1;

                    if (result.wasNull()) {
                        nextId = 1001;
                    }

                    return "MEC" + nextId;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating mechanic ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Mechanic
    public boolean addMechanic(Mechanic mechanic) {

        if (mechanic == null
                || mechanic.getMechanicId() == null
                || mechanic.getSpecialization() == null) {
            return false;
        }

        String sql = "INSERT INTO mechanic "
                + "(mechanic_id, first_name, last_name, email, "
                + "phone_number, password, specialization, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanic.getMechanicId());
                statement.setString(2, mechanic.getFirstName());
                statement.setString(3, mechanic.getLastName());
                statement.setString(4, mechanic.getEmail());
                statement.setString(5, mechanic.getPhoneNumber());
                statement.setString(6, mechanic.getPassword());
                statement.setString(7,
                        mechanic.getSpecialization().name());
                statement.setBoolean(8, mechanic.isActive());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding mechanic: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean updateMechanic(Mechanic mechanic) {

        if (mechanic == null || mechanic.getMechanicId() == null
                || mechanic.getSpecialization() == null) {
            return false;
        }

        String sql = "UPDATE mechanic SET first_name = ?, "
                + "last_name = ?, email = ?, phone_number = ?, "
                + "password = ?, specialization = ?, active = ? "
                + "WHERE mechanic_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanic.getFirstName());
                statement.setString(2, mechanic.getLastName());
                statement.setString(3, mechanic.getEmail());
                statement.setString(4, mechanic.getPhoneNumber());
                statement.setString(5, mechanic.getPassword());
                statement.setString(6, mechanic.getSpecialization().name());
                statement.setBoolean(7, mechanic.isActive());
                statement.setString(8, mechanic.getMechanicId());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating mechanic: " + e.getMessage());
            return false;
        }
    }

    // Find Mechanic By Email
    public Mechanic findMechanicByEmail(String email) {

        String sql = "SELECT * FROM mechanic WHERE email = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractMechanic(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding mechanic by email: "
                    + e.getMessage());
        }

        return null;
    }

    // Find Mechanic By Phone
    public Mechanic findMechanicByPhone(String phoneNumber) {

        String sql = "SELECT * FROM mechanic WHERE phone_number = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, phoneNumber);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractMechanic(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding mechanic by phone: "
                    + e.getMessage());
        }

        return null;
    }

    // Find Mechanic By ID
    public Mechanic findMechanicById(String mechanicId) {

        String sql = "SELECT * FROM mechanic WHERE mechanic_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanicId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractMechanic(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding mechanic by ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Get All Mechanics
    public ArrayList<Mechanic> getAllMechanics() {

        ArrayList<Mechanic> mechanics = new ArrayList<>();

        String sql = "SELECT * FROM mechanic";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return mechanics;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    mechanics.add(extractMechanic(result));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving mechanics: "
                    + e.getMessage());
        }

        return mechanics;
    }

    // Get Total Mechanics
    public int getTotalMechanics() {

        String sql = "SELECT COUNT(*) FROM mechanic";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return 0;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error counting mechanics: "
                    + e.getMessage());
        }

        return 0;
    }

    public boolean deactivateMechanic(String mechanicId) {

        String sql = "UPDATE mechanic SET active = FALSE WHERE mechanic_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanicId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deactivating mechanic: " + e.getMessage());
            return false;
        }
    }

    // Convert ResultSet Into Mechanic Object
    private Mechanic extractMechanic(ResultSet result)
            throws SQLException {

        Mechanic mechanic = new Mechanic(
                result.getString("mechanic_id"),
                result.getString("first_name"),
                result.getString("last_name"),
                result.getString("email"),
                result.getString("phone_number"),
                result.getString("password"),
                MechanicSpecialization.valueOf(
                        result.getString("specialization")));

        mechanic.setActive(result.getBoolean("active"));

        return mechanic;
    }
}