
package dao;

import model.Borrower;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BorrowerDAO {

    // ADD BORROWER
    public boolean addBorrower(Borrower borrower) {

        String sql = "INSERT INTO borrowers "
                + "(school_id_number, full_name, borrower_type, "
                + "department_course, contact_info, account_status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, borrower.getSchoolIdNumber());
                statement.setString(2, borrower.getFullName());
                statement.setString(3, borrower.getBorrowerType());
                statement.setString(4, borrower.getDepartmentCourse());
                statement.setString(5, borrower.getContactInfo());
                statement.setString(6, borrower.getAccountStatus());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding borrower: " + e.getMessage());
            return false;
        }
    }

    // DISPLAY ALL BORROWERS
    public List<Map<String, Object>> getAllBorrowers() {

        List<Map<String, Object>> borrowerList = new ArrayList<>();

        String sql = "SELECT * FROM borrowers ORDER BY borrower_id";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return borrowerList;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Map<String, Object> borrower = new HashMap<>();

                    borrower.put("borrower_id", result.getInt("borrower_id"));
                    borrower.put("school_id_number", result.getString("school_id_number"));
                    borrower.put("full_name", result.getString("full_name"));
                    borrower.put("borrower_type", result.getString("borrower_type"));
                    borrower.put("department_course", result.getString("department_course"));
                    borrower.put("contact_info", result.getString("contact_info"));
                    borrower.put("account_status", result.getString("account_status"));

                    borrowerList.add(borrower);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving borrowers: " + e.getMessage());
        }

        return borrowerList;
    }

    // SEARCH BORROWER BY ID
    public Map<String, Object> getBorrowerById(int borrowerId) {

        String sql = "SELECT * FROM borrowers WHERE borrower_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, borrowerId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        Map<String, Object> borrower = new HashMap<>();

                        borrower.put("borrower_id", result.getInt("borrower_id"));
                        borrower.put("school_id_number", result.getString("school_id_number"));
                        borrower.put("full_name", result.getString("full_name"));
                        borrower.put("borrower_type", result.getString("borrower_type"));
                        borrower.put("department_course", result.getString("department_course"));
                        borrower.put("contact_info", result.getString("contact_info"));
                        borrower.put("account_status", result.getString("account_status"));

                        return borrower;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching borrower: " + e.getMessage());
        }

        return null;
    }

    // UPDATE BORROWER
    public boolean updateBorrower(int borrowerId, Borrower borrower) {

        String sql = "UPDATE borrowers SET school_id_number = ?, "
                + "full_name = ?, borrower_type = ?, department_course = ?, "
                + "contact_info = ?, account_status = ? "
                + "WHERE borrower_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, borrower.getSchoolIdNumber());
                statement.setString(2, borrower.getFullName());
                statement.setString(3, borrower.getBorrowerType());
                statement.setString(4, borrower.getDepartmentCourse());
                statement.setString(5, borrower.getContactInfo());
                statement.setString(6, borrower.getAccountStatus());
                statement.setInt(7, borrowerId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating borrower: " + e.getMessage());
            return false;
        }
    }

    // DELETE BORROWER
    public boolean deleteBorrower(int borrowerId) {

        String sql = "DELETE FROM borrowers WHERE borrower_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, borrowerId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting borrower: " + e.getMessage());
            return false;
        }
    }
}
