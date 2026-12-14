
package gui;

import dao.EquipmentDAO;
import model.Equipment;
import model.Laptop;
import model.Projector;
import model.LaboratoryDevice;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class EquipmentFrame extends JFrame {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    private JTable equipmentTable;
    private DefaultTableModel tableModel;

    private final Map<String, Object> loggedInUser;

    public EquipmentFrame(Map<String, Object> user) {

        loggedInUser = user;

        setTitle("Equipment Management");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        loadEquipment();
    }

    private void createUI() {

        setLayout(new BorderLayout(15, 15));

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 5, 20));

        JLabel title = new JLabel("Equipment Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JButton backButton = new JButton("Back to Dashboard");

        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(loggedInUser).setVisible(true);
        });

        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "ID",
            "Asset Tag",
            "Equipment Name",
            "Category",
            "Serial Number",
            "Status",
            "Condition",
            "Notes"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);
        equipmentTable.setRowHeight(28);
        equipmentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(equipmentTable);

        add(scrollPane, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Equipment");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addEquipment());
        editButton.addActionListener(e -> editEquipment());
        deleteButton.addActionListener(e -> deleteEquipment());
        refreshButton.addActionListener(e -> loadEquipment());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadEquipment() {

        tableModel.setRowCount(0);

        List<Map<String, Object>> equipmentList =
                equipmentDAO.getAllEquipment();

        for (Map<String, Object> equipment : equipmentList) {

            tableModel.addRow(new Object[] {
                equipment.get("equipment_id"),
                equipment.get("asset_tag"),
                equipment.get("equipment_name"),
                equipment.get("category"),
                equipment.get("serial_number"),
                equipment.get("current_status"),
                equipment.get("condition_status"),
                equipment.get("notes")
            });
        }
    }

    private void addEquipment() {

        JTextField assetTag = new JTextField();
        JTextField equipmentName = new JTextField();
        JComboBox<String> category = new JComboBox<>(
                new String[] {
                    "LAPTOP",
                    "PROJECTOR",
                    "LABORATORY_DEVICE"
                });
        JTextField serialNumber = new JTextField();

        JComboBox<String> condition = new JComboBox<>(
                new String[] {"GOOD", "FAIR", "DAMAGED"});

        JTextField notes = new JTextField();

        Object[] fields = {
            "Asset Tag:", assetTag,
            "Equipment Name:", equipmentName,
            "Category:", category,
            "Serial Number:", serialNumber,
            "Condition:", condition,
            "Notes:", notes
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Equipment",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            if (assetTag.getText().trim().isEmpty()
                    || equipmentName.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Asset tag and equipment name are required.");
                return;
            }

            Equipment equipment;

            String selectedCategory =
                    category.getSelectedItem().toString();

            switch (selectedCategory) {
                case "LAPTOP":
                    equipment = new Laptop();
                    break;

                case "PROJECTOR":
                    equipment = new Projector();
                    break;

                default:
                    equipment = new LaboratoryDevice();
                    break;
            }

            equipment.setAssetTag(assetTag.getText().trim());
            equipment.setEquipmentName(
                    equipmentName.getText().trim());
            equipment.setSerialNumber(
                    serialNumber.getText().trim());
            equipment.setCurrentStatus("AVAILABLE");
            equipment.setConditionStatus(
                    condition.getSelectedItem().toString());
            equipment.setNotes(notes.getText().trim());

            boolean success = equipmentDAO.addEquipment(equipment);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Equipment added successfully!");
                loadEquipment();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Unable to add equipment. Check the asset tag.");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editEquipment() {

        int selectedRow = equipmentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an equipment record.");
            return;
        }

        int equipmentId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString());

        Map<String, Object> existing =
                equipmentDAO.getEquipmentById(equipmentId);

        if (existing == null) {
            JOptionPane.showMessageDialog(
                    this, "Equipment record not found.");
            return;
        }

        JTextField assetTag = new JTextField(
                String.valueOf(existing.get("asset_tag")));

        JTextField equipmentName = new JTextField(
                String.valueOf(existing.get("equipment_name")));

        JTextField serialNumber = new JTextField(
                String.valueOf(existing.get("serial_number")));

        JTextField notes = new JTextField(
                String.valueOf(existing.get("notes") == null
                        ? "" : existing.get("notes")));

        JComboBox<String> condition = new JComboBox<>(
                new String[] {"GOOD", "FAIR", "DAMAGED"});

        condition.setSelectedItem(
                existing.get("condition_status"));

        Object[] fields = {
            "Asset Tag:", assetTag,
            "Equipment Name:", equipmentName,
            "Serial Number:", serialNumber,
            "Condition:", condition,
            "Notes:", notes
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Edit Equipment",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String category =
                    String.valueOf(existing.get("category"));

            Equipment equipment;

            switch (category.toUpperCase()) {
                case "LAPTOP":
                    equipment = new Laptop();
                    break;

                case "PROJECTOR":
                    equipment = new Projector();
                    break;

                default:
                    equipment = new LaboratoryDevice();
                    break;
            }

            equipment.setAssetTag(assetTag.getText().trim());
            equipment.setEquipmentName(
                    equipmentName.getText().trim());
            equipment.setSerialNumber(
                    serialNumber.getText().trim());
            equipment.setCurrentStatus(
                    String.valueOf(existing.get("current_status")));
            equipment.setConditionStatus(
                    condition.getSelectedItem().toString());
            equipment.setNotes(notes.getText().trim());

            boolean success =
                    equipmentDAO.updateEquipment(equipmentId, equipment);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Equipment updated successfully!");
                loadEquipment();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Unable to update equipment.");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEquipment() {

        int selectedRow = equipmentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an equipment record.");
            return;
        }

        int equipmentId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString());

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this equipment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {

            boolean success =
                    equipmentDAO.deleteEquipment(equipmentId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Equipment deleted successfully!");
                loadEquipment();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete this equipment. It may have borrowing history.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
