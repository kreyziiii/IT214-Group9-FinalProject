
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReturnDAO {

    // CREATE: Record an equipment return
    public boolean addReturn(
            int transactionId,
            LocalDate actualReturnDate,
            String conditionOnReturn,
            String returnRemarks) {

        Connection connection = null;

        if (actualReturnDate == null ||
                conditionOnReturn == null ||
                conditionOnReturn.trim().isEmpty()) {
            System.out.println("Return date and condition are required.");
            return false;
        }

        try {
            connection = DatabaseConnection.getConnection();

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            int equipmentId;

            // Check and lock borrowing transaction
            String transactionSQL =
                    "SELECT equipment_id, transaction_status " +
                    "FROM borrowing_transactions " +
                    "WHERE transaction_id = ? FOR UPDATE";

            try (PreparedStatement stmt =
                    connection.prepareStatement(transactionSQL)) {

                stmt.setInt(1, transactionId);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Borrowing transaction not found.");
                        connection.rollback();
                        return false;
                    }

                    String status = rs.getString("transaction_status");

                    if (!"ACTIVE".equalsIgnoreCase(status)) {
                        System.out.println(
                                "Transaction is not active or was already returned.");
                        connection.rollback();
                        return false;
                    }

                    equipmentId = rs.getInt("equipment_id");
                }
            }

            // Insert return record
            String insertSQL =
                    "INSERT INTO return_records " +
                    "(transaction_id, actual_return_date, " +
                    "condition_on_return, return_remarks) " +
                    "VALUES (?, ?, ?, ?)";

            try (PreparedStatement stmt =
                    connection.prepareStatement(insertSQL)) {

                stmt.setInt(1, transactionId);
                stmt.setDate(2, Date.valueOf(actualReturnDate));
                stmt.setString(3, conditionOnReturn.trim());
                stmt.setString(4, returnRemarks);

                stmt.executeUpdate();
            }

            // Mark borrowing transaction as RETURNED
            String updateTransactionSQL =
                    "UPDATE borrowing_transactions " +
                    "SET transaction_status = 'RETURNED' " +
                    "WHERE transaction_id = ?";

            try (PreparedStatement stmt =
                    connection.prepareStatement(updateTransactionSQL)) {

                stmt.setInt(1, transactionId);
                stmt.executeUpdate();
            }

            // Determine equipment status after return
            String equipmentStatus = "AVAILABLE";

            String condition = conditionOnReturn.trim()
                    .toUpperCase();

            if (condition.equals("DAMAGED") ||
                    condition.equals("NEEDS REPAIR") ||
                    condition.equals("NEEDS_REPAIR")) {

                equipmentStatus = "MAINTENANCE";
            }

            // Update equipment status
            String updateEquipmentSQL =
                    "UPDATE equipment SET current_status = ? " +
                    "WHERE equipment_id = ?";

            try (PreparedStatement stmt =
                    connection.prepareStatement(updateEquipmentSQL)) {

                stmt.setString(1, equipmentStatus);
                stmt.setInt(2, equipmentId);

                stmt.executeUpdate();
            }

            connection.commit();

            System.out.println("Return recorded successfully!");
            System.out.println("Equipment status: " + equipmentStatus);

            return true;

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            System.out.println("Error recording return: " + e.getMessage());
            return false;

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // READ: Get all return records
    public List<Map<String, Object>> getAllReturns() {

        List<Map<String, Object>> returns = new ArrayList<>();

        String sql =
                "SELECT r.*, t.borrower_id, t.equipment_id, " +
                "b.full_name, e.equipment_name, e.asset_tag " +
                "FROM return_records r " +
                "JOIN borrowing_transactions t " +
                "ON r.transaction_id = t.transaction_id " +
                "JOIN borrowers b ON t.borrower_id = b.borrower_id " +
                "JOIN equipment e ON t.equipment_id = e.equipment_id " +
                "ORDER BY r.return_id DESC";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return returns;
            }

            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> row = new HashMap<>();

                    row.put("return_id", rs.getInt("return_id"));
                    row.put("transaction_id", rs.getInt("transaction_id"));
                    row.put("borrower_name", rs.getString("full_name"));
                    row.put("equipment_name",
                            rs.getString("equipment_name"));
                    row.put("asset_tag", rs.getString("asset_tag"));
                    row.put("actual_return_date",
                            rs.getDate("actual_return_date"));
                    row.put("condition_on_return",
                            rs.getString("condition_on_return"));
                    row.put("return_remarks",
                            rs.getString("return_remarks"));

                    returns.add(row);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving returns: " + e.getMessage());
        }

        return returns;
    }

    // READ: Get one return record by ID
    public Map<String, Object> getReturnById(int returnId) {

        String sql =
                "SELECT r.*, t.borrower_id, t.equipment_id, " +
                "b.full_name, e.equipment_name, e.asset_tag " +
                "FROM return_records r " +
                "JOIN borrowing_transactions t " +
                "ON r.transaction_id = t.transaction_id " +
                "JOIN borrowers b ON t.borrower_id = b.borrower_id " +
                "JOIN equipment e ON t.equipment_id = e.equipment_id " +
                "WHERE r.return_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setInt(1, returnId);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        Map<String, Object> row = new HashMap<>();

                        row.put("return_id", rs.getInt("return_id"));
                        row.put("transaction_id",
                                rs.getInt("transaction_id"));
                        row.put("borrower_name",
                                rs.getString("full_name"));
                        row.put("equipment_name",
                                rs.getString("equipment_name"));
                        row.put("asset_tag", rs.getString("asset_tag"));
                        row.put("actual_return_date",
                                rs.getDate("actual_return_date"));
                        row.put("condition_on_return",
                                rs.getString("condition_on_return"));
                        row.put("return_remarks",
                                rs.getString("return_remarks"));

                        return row;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving return: " + e.getMessage());
        }

        return null;
    }
}
