
package gui;

import dao.BorrowerDAO;
import model.Borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class BorrowerFrame extends JFrame {

    private final Map<String, Object> loggedInUser;
    private final BorrowerDAO borrowerDAO = new BorrowerDAO();

    private JTable borrowerTable;
    private DefaultTableModel tableModel;

    public BorrowerFrame(Map<String, Object> loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("Borrower Management");
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Borrower Management");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "ID", "School ID", "Full Name", "Type",
            "Department/Course", "Contact", "Account Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        borrowerTable = new JTable(tableModel);
        borrowerTable.setRowHeight(25);

        add(new JScrollPane(borrowerTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addButton = new JButton("Add Borrower");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back to Dashboard");

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addBorrower());
        editButton.addActionListener(e -> editBorrower());
        deleteButton.addActionListener(e -> deleteBorrower());
        refreshButton.addActionListener(e -> loadBorrowers());

        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(loggedInUser).setVisible(true);
        });

        loadBorrowers();
    }

    private void loadBorrowers() {
        tableModel.setRowCount(0);

        try {
            List<Map<String, Object>> borrowers =
                    borrowerDAO.getAllBorrowers();

            for (Map<String, Object> borrower : borrowers) {
                tableModel.addRow(new Object[]{
                    borrower.get("borrower_id"),
                    borrower.get("school_id_number"),
                    borrower.get("full_name"),
                    borrower.get("borrower_type"),
                    borrower.get("department_course"),
                    borrower.get("contact_info"),
                    borrower.get("account_status")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load borrowers: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addBorrower() {
        Borrower borrower = showBorrowerForm(null);

        if (borrower == null) {
            return;
        }

        try {
            if (borrowerDAO.addBorrower(borrower)) {
                JOptionPane.showMessageDialog(this, "Borrower added successfully!");
                loadBorrowers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add borrower.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editBorrower() {
        int selectedRow = borrowerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a borrower first.");
            return;
        }

        int borrowerId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        Borrower borrower = new Borrower();
        borrower.setSchoolIdNumber(tableModel.getValueAt(selectedRow, 1).toString());
        borrower.setFullName(tableModel.getValueAt(selectedRow, 2).toString());
        borrower.setBorrowerType(tableModel.getValueAt(selectedRow, 3).toString());
        borrower.setDepartmentCourse(tableModel.getValueAt(selectedRow, 4).toString());
        borrower.setContactInfo(tableModel.getValueAt(selectedRow, 5).toString());
        borrower.setAccountStatus(tableModel.getValueAt(selectedRow, 6).toString());

        Borrower updatedBorrower = showBorrowerForm(borrower);

        if (updatedBorrower == null) {
            return;
        }

        try {
            if (borrowerDAO.updateBorrower(borrowerId, updatedBorrower)) {
                JOptionPane.showMessageDialog(this, "Borrower updated successfully!");
                loadBorrowers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update borrower.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteBorrower() {
        int selectedRow = borrowerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a borrower first.");
            return;
        }

        int borrowerId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        String borrowerName = tableModel.getValueAt(selectedRow, 2).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + borrowerName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (borrowerDAO.deleteBorrower(borrowerId)) {
                JOptionPane.showMessageDialog(this, "Borrower deleted successfully!");
                loadBorrowers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete borrower.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "This borrower may have borrowing records linked to their account.\n"
                    + "They cannot be deleted while those records exist.\n\n"
                    + ex.getMessage(),
                    "Unable to Delete",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private Borrower showBorrowerForm(Borrower existingBorrower) {

        JTextField schoolIdField = new JTextField();
        JTextField fullNameField = new JTextField();
        JTextField departmentField = new JTextField();
        JTextField contactField = new JTextField();

        JComboBox<String> typeCombo = new JComboBox<>(
                new String[]{"STUDENT", "FACULTY", "STAFF"}
        );

        JComboBox<String> statusCombo = new JComboBox<>(
                new String[]{"ACTIVE", "INACTIVE"}
        );

        if (existingBorrower != null) {
            schoolIdField.setText(existingBorrower.getSchoolIdNumber());
            fullNameField.setText(existingBorrower.getFullName());
            departmentField.setText(existingBorrower.getDepartmentCourse());
            contactField.setText(existingBorrower.getContactInfo());
            typeCombo.setSelectedItem(existingBorrower.getBorrowerType());
            statusCombo.setSelectedItem(existingBorrower.getAccountStatus());
        }

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));

        panel.add(new JLabel("School ID Number:"));
        panel.add(schoolIdField);

        panel.add(new JLabel("Full Name:"));
        panel.add(fullNameField);

        panel.add(new JLabel("Borrower Type:"));
        panel.add(typeCombo);

        panel.add(new JLabel("Department/Course:"));
        panel.add(departmentField);

        panel.add(new JLabel("Contact Information:"));
        panel.add(contactField);

        panel.add(new JLabel("Account Status:"));
        panel.add(statusCombo);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                existingBorrower == null ? "Add Borrower" : "Edit Borrower",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        if (schoolIdField.getText().trim().isEmpty()
                || fullNameField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "School ID and Full Name are required."
            );

            return showBorrowerForm(existingBorrower);
        }

        Borrower borrower = new Borrower();

        borrower.setSchoolIdNumber(schoolIdField.getText().trim());
        borrower.setFullName(fullNameField.getText().trim());
        borrower.setBorrowerType(typeCombo.getSelectedItem().toString());
        borrower.setDepartmentCourse(departmentField.getText().trim());
        borrower.setContactInfo(contactField.getText().trim());
        borrower.setAccountStatus(statusCombo.getSelectedItem().toString());

        return borrower;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new BorrowerFrame(new java.util.HashMap<>()).setVisible(true)
        );
    }
}
