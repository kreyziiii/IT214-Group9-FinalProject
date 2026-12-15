
package dao;

import model.BorrowingTransaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BorrowTransactionDAO {

    // CREATE: Add a borrowing transaction
    public boolean addBorrowing(BorrowingTransaction transaction) {

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            // Check if borrower exists and is ACTIVE
            String borrowerSQL =
                "SELECT account_status FROM borrowers WHERE borrower_id = ?";

            try (PreparedStatement borrowerStmt =
                    connection.prepareStatement(borrowerSQL)) {

                borrowerStmt.setInt(1, transaction.getBorrowerId());

                try (ResultSet rs = borrowerStmt.executeQuery()) {
                    if (!rs.next() ||
                        !"ACTIVE".equalsIgnoreCase(rs.getString("account_status"))) {

                        System.out.println("Borrower is not active or does not exist.");
                        connection.rollback();
                        return false;
                    }
                }
            }

            // Check if equipment exists and is AVAILABLE
            String equipmentSQL =
                "SELECT current_status FROM equipment WHERE equipment_id = ? FOR UPDATE";

            try (PreparedStatement equipmentStmt =
                    connection.prepareStatement(equipmentSQL)) {

                equipmentStmt.setInt(1, transaction.getEquipmentId());

                try (ResultSet rs = equipmentStmt.executeQuery()) {
                    if (!rs.next() ||
                        !"AVAILABLE".equalsIgnoreCase(rs.getString("current_status"))) {

                        System.out.println("Equipment is unavailable or does not exist.");
                        connection.rollback();
                        return false;
                    }
                }
            }

            // Insert borrowing transaction
            String insertSQL =
                "INSERT INTO borrowing_transactions " +
                "(borrower_id, equipment_id, borrowing_date, " +
                "expected_return_date, transaction_status, remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement insertStmt =
                    connection.prepareStatement(insertSQL)) {

                insertStmt.setInt(1, transaction.getBorrowerId());
                insertStmt.setInt(2, transaction.getEquipmentId());
                insertStmt.setDate(3,
                    java.sql.Date.valueOf(transaction.getBorrowingDate()));
                insertStmt.setDate(4,
                    java.sql.Date.valueOf(transaction.getExpectedReturnDate()));
                insertStmt.setString(5, transaction.getTransactionStatus());
                insertStmt.setString(6, transaction.getRemarks());

                insertStmt.executeUpdate();
            }

            // Update equipment status
            String updateEquipmentSQL =
                "UPDATE equipment SET current_status = 'BORROWED' " +
                "WHERE equipment_id = ?";

            try (PreparedStatement updateStmt =
                    connection.prepareStatement(updateEquipmentSQL)) {

                updateStmt.setInt(1, transaction.getEquipmentId());
                updateStmt.executeUpdate();
            }

            connection.commit();

            System.out.println("Borrowing transaction created successfully!");
            return true;

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            System.out.println("Error adding borrowing transaction: " + e.getMessage());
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

    // READ: Get all borrowing transactions
    public List<Map<String, Object>> getAllBorrowings() {

        List<Map<String, Object>> borrowings = new ArrayList<>();

        String sql =
            "SELECT t.*, b.full_name, e.equipment_name, e.asset_tag " +
            "FROM borrowing_transactions t " +
            "JOIN borrowers b ON t.borrower_id = b.borrower_id " +
            "JOIN equipment e ON t.equipment_id = e.equipment_id " +
            "ORDER BY t.transaction_id DESC";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return borrowings;
            }

            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> row = new HashMap<>();

                    row.put("transaction_id", rs.getInt("transaction_id"));
                    row.put("borrower_id", rs.getInt("borrower_id"));
                    row.put("equipment_id", rs.getInt("equipment_id"));
                    row.put("borrower_name", rs.getString("full_name"));
                    row.put("equipment_name", rs.getString("equipment_name"));
                    row.put("asset_tag", rs.getString("asset_tag"));
                    row.put("borrowing_date", rs.getDate("borrowing_date"));
                    row.put("expected_return_date",
                        rs.getDate("expected_return_date"));
                    row.put("transaction_status",
                        rs.getString("transaction_status"));
                    row.put("remarks", rs.getString("remarks"));

                    borrowings.add(row);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving borrowing transactions: "
                + e.getMessage());
        }

        return borrowings;
    }

    // READ: Get one borrowing transaction by ID
    public Map<String, Object> getBorrowingById(int transactionId) {

        String sql =
            "SELECT t.*, b.full_name, e.equipment_name, e.asset_tag " +
            "FROM borrowing_transactions t " +
            "JOIN borrowers b ON t.borrower_id = b.borrower_id " +
            "JOIN equipment e ON t.equipment_id = e.equipment_id " +
            "WHERE t.transaction_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setInt(1, transactionId);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        Map<String, Object> row = new HashMap<>();

                        row.put("transaction_id",
                            rs.getInt("transaction_id"));
                        row.put("borrower_id", rs.getInt("borrower_id"));
                        row.put("equipment_id", rs.getInt("equipment_id"));
                        row.put("borrower_name", rs.getString("full_name"));
                        row.put("equipment_name",
                            rs.getString("equipment_name"));
                        row.put("asset_tag", rs.getString("asset_tag"));
                        row.put("borrowing_date",
                            rs.getDate("borrowing_date"));
                        row.put("expected_return_date",
                            rs.getDate("expected_return_date"));
                        row.put("transaction_status",
                            rs.getString("transaction_status"));
                        row.put("remarks", rs.getString("remarks"));

                        return row;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving borrowing transaction: "
                + e.getMessage());
        }

        return null;
    }
}
