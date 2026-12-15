
package dao;

import model.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipmentDAO {

    // ADD EQUIPMENT
    public boolean addEquipment(Equipment equipment) {

        String sql = "INSERT INTO equipment "
                + "(asset_tag, equipment_name, category, serial_number, "
                + "current_status, condition_status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (connection == null) {
                return false;
            }

            statement.setString(1, equipment.getAssetTag());
            statement.setString(2, equipment.getEquipmentName());
            statement.setString(3, equipment.getCategory());
            statement.setString(4, equipment.getSerialNumber());
            statement.setString(5, equipment.getCurrentStatus());
            statement.setString(6, equipment.getConditionStatus());
            statement.setString(7, equipment.getNotes());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding equipment: " + e.getMessage());
            return false;
        }
    }

    // DISPLAY ALL EQUIPMENT
    public List<Map<String, Object>> getAllEquipment() {

        List<Map<String, Object>> equipmentList = new ArrayList<>();

        String sql = "SELECT * FROM equipment ORDER BY equipment_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Map<String, Object> equipment = new HashMap<>();

                equipment.put("equipment_id", result.getInt("equipment_id"));
                equipment.put("asset_tag", result.getString("asset_tag"));
                equipment.put("equipment_name", result.getString("equipment_name"));
                equipment.put("category", result.getString("category"));
                equipment.put("serial_number", result.getString("serial_number"));
                equipment.put("current_status", result.getString("current_status"));
                equipment.put("condition_status", result.getString("condition_status"));
                equipment.put("notes", result.getString("notes"));

                equipmentList.add(equipment);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving equipment: " + e.getMessage());
        }

        return equipmentList;
    }

    // SEARCH EQUIPMENT BY ID
    public Map<String, Object> getEquipmentById(int equipmentId) {

        String sql = "SELECT * FROM equipment WHERE equipment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Map<String, Object> equipment = new HashMap<>();

                    equipment.put("equipment_id", result.getInt("equipment_id"));
                    equipment.put("asset_tag", result.getString("asset_tag"));
                    equipment.put("equipment_name", result.getString("equipment_name"));
                    equipment.put("category", result.getString("category"));
                    equipment.put("serial_number", result.getString("serial_number"));
                    equipment.put("current_status", result.getString("current_status"));
                    equipment.put("condition_status", result.getString("condition_status"));
                    equipment.put("notes", result.getString("notes"));

                    return equipment;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching equipment: " + e.getMessage());
        }

        return null;
    }

    // UPDATE EQUIPMENT
    public boolean updateEquipment(int equipmentId, Equipment equipment) {

        String sql = "UPDATE equipment SET asset_tag = ?, equipment_name = ?, "
                + "category = ?, serial_number = ?, current_status = ?, "
                + "condition_status = ?, notes = ? WHERE equipment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, equipment.getAssetTag());
            statement.setString(2, equipment.getEquipmentName());
            statement.setString(3, equipment.getCategory());
            statement.setString(4, equipment.getSerialNumber());
            statement.setString(5, equipment.getCurrentStatus());
            statement.setString(6, equipment.getConditionStatus());
            statement.setString(7, equipment.getNotes());
            statement.setInt(8, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating equipment: " + e.getMessage());
            return false;
        }
    }

    // DELETE EQUIPMENT
    public boolean deleteEquipment(int equipmentId) {

        String sql = "DELETE FROM equipment WHERE equipment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting equipment: " + e.getMessage());
            return false;
        }
    }
}
