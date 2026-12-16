package revora.manager;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import revora.model.ServiceRequest;
import revora.enums.ServiceCategory;
import revora.enums.ServiceStatus;
import revora.utility.DBConnection;

public class ServiceManager {

    public ServiceManager() {
    }

    // Generate Unique Service Request ID
    public String generateRequestId() {

        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(request_id, 4) "
                + "AS UNSIGNED)), 1000) + 1 FROM service_request "
                + "WHERE request_id LIKE 'SRV%'";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return "SRV" + result.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error generating request ID: "
                    + e.getMessage());
        }

        return null;
    }

    // Add Service Request
    public boolean addServiceRequest(ServiceRequest request) {

        if (request == null || request.getRequestId() == null) {
            return false;
        }

        String sql = "INSERT INTO service_request "
                + "(request_id, owner_id, vehicle_id, service_category, "
                + "description, preferred_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, request.getRequestId());
                statement.setString(2, request.getOwnerId());
                statement.setString(3, request.getVehicleId());
                statement.setString(4,
                        request.getServiceCategory().name());
                statement.setString(5, request.getDescription());
                statement.setDate(6,
                        Date.valueOf(request.getPreferredDate()));
                statement.setString(7, request.getStatus().name());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding service request: "
                    + e.getMessage());
            return false;
        }
    }

    // Find Service Request By ID
    public ServiceRequest findRequestById(String requestId) {

        String sql = "SELECT * FROM service_request WHERE request_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, requestId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return extractServiceRequest(result);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding service request: "
                    + e.getMessage());
        }

        return null;
    }

    // Get All Service Requests Of An Owner
    public ArrayList<ServiceRequest> getRequestsByOwner(String ownerId) {

        ArrayList<ServiceRequest> ownerRequests = new ArrayList<>();

        String sql = "SELECT * FROM service_request "
                + "WHERE owner_id = ? ORDER BY preferred_date DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return ownerRequests;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, ownerId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        ownerRequests.add(
                                extractServiceRequest(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving owner requests: "
                    + e.getMessage());
        }

        return ownerRequests;
    }

    // Update Service Request Status
    public boolean updateRequestStatus(
            String requestId, ServiceStatus status) {

        if (requestId == null || status == null) {
            return false;
        }

        String sql = "UPDATE service_request SET status = ? "
                + "WHERE request_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, status.name());
                statement.setString(2, requestId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating request status: "
                    + e.getMessage());
            return false;
        }
    }

    // Cancel Pending Service Request
    public boolean cancelRequest(
            String requestId, String ownerId) {

        if (requestId == null || ownerId == null) {
            return false;
        }

        String sql = "UPDATE service_request "
                + "SET status = ? "
                + "WHERE request_id = ? "
                + "AND owner_id = ? "
                + "AND status = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1,
                        ServiceStatus.CANCELLED.name());

                statement.setString(2, requestId);
                statement.setString(3, ownerId);

                statement.setString(4,
                        ServiceStatus.PENDING.name());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error cancelling service request: "
                    + e.getMessage());
            return false;
        }
    }

    // Remove Requests Belonging To A Vehicle
    public void removeRequestsByVehicle(String vehicleId) {

        String sql = "DELETE FROM service_request WHERE vehicle_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, vehicleId);
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Error removing vehicle requests: "
                    + e.getMessage());
        }
    }

    // Remove Requests Belonging To An Owner
    public void removeRequestsByOwner(String ownerId) {

        String sql = "DELETE FROM service_request WHERE owner_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, ownerId);
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Error removing owner requests: "
                    + e.getMessage());
        }
    }

    // Get Total Service Requests
    public int getTotalRequests() {

        String sql = "SELECT COUNT(*) FROM service_request";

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
            System.out.println("Error counting service requests: "
                    + e.getMessage());
        }

        return 0;
    }

    private ServiceRequest extractServiceRequest(
            ResultSet result) throws SQLException {

        ServiceRequest request = new ServiceRequest(
                result.getString("request_id"),
                result.getString("owner_id"),
                result.getString("vehicle_id"),
                ServiceCategory.valueOf(
                        result.getString("service_category")),
                result.getString("description"),
                result.getDate("preferred_date").toLocalDate(),
                ServiceStatus.valueOf(
                        result.getString("status")));

        request.setMechanicId(result.getString("mechanic_id"));

        return request;
    }

    // Get All Available Service Requests
    public ArrayList<ServiceRequest> getAvailableRequests() {

        ArrayList<ServiceRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM service_request "
                + "WHERE status = ? AND mechanic_id IS NULL "
                + "ORDER BY preferred_date ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return requests;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, ServiceStatus.PENDING.name());

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        requests.add(extractServiceRequest(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving available requests: "
                    + e.getMessage());
        }

        return requests;
    }

    // Accept Service Request and Assign Mechanic
    public boolean acceptRequest(String requestId, String mechanicId) {

        if (requestId == null || mechanicId == null) {
            return false;
        }

        String sql = "UPDATE service_request "
                + "SET mechanic_id = ?, status = ? "
                + "WHERE request_id = ? "
                + "AND status = ? "
                + "AND mechanic_id IS NULL";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanicId);
                statement.setString(2, ServiceStatus.ACCEPTED.name());
                statement.setString(3, requestId);
                statement.setString(4, ServiceStatus.PENDING.name());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error accepting service request: "
                    + e.getMessage());
            return false;
        }
    }

    // Get Service Requests Assigned To A Mechanic
    public ArrayList<ServiceRequest> getAssignedRequests(String mechanicId) {

        ArrayList<ServiceRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM service_request "
                + "WHERE mechanic_id = ? "
                + "AND status IN (?, ?) "
                + "ORDER BY preferred_date ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return requests;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanicId);
                statement.setString(2, ServiceStatus.ACCEPTED.name());
                statement.setString(3, ServiceStatus.IN_PROGRESS.name());

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        requests.add(extractServiceRequest(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving assigned requests: "
                    + e.getMessage());
        }

        return requests;
    }

    // Update Status Of A Mechanic's Assigned Request
    public boolean updateAssignedRequestStatus(
            String requestId,
            String mechanicId,
            ServiceStatus currentStatus,
            ServiceStatus newStatus) {

        if (requestId == null || mechanicId == null
                || currentStatus == null || newStatus == null) {
            return false;
        }

        boolean validTransition = (currentStatus == ServiceStatus.ACCEPTED
                && newStatus == ServiceStatus.IN_PROGRESS)
                ||
                (currentStatus == ServiceStatus.IN_PROGRESS
                        && newStatus == ServiceStatus.COMPLETED);

        if (!validTransition) {
            return false;
        }

        String sql = "UPDATE service_request SET status = ? "
                + "WHERE request_id = ? "
                + "AND mechanic_id = ? "
                + "AND status = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, newStatus.name());
                statement.setString(2, requestId);
                statement.setString(3, mechanicId);
                statement.setString(4, currentStatus.name());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating assigned request: "
                    + e.getMessage());
            return false;
        }
    }

    // Get Completed Service Requests For A Mechanic
    public ArrayList<ServiceRequest> getMechanicServiceHistory(
            String mechanicId) {

        ArrayList<ServiceRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM service_request "
                + "WHERE mechanic_id = ? "
                + "AND status = ? "
                + "ORDER BY preferred_date DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return requests;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, mechanicId);
                statement.setString(2, ServiceStatus.COMPLETED.name());

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        requests.add(extractServiceRequest(result));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving service history: "
                    + e.getMessage());
        }

        return requests;
    }
}