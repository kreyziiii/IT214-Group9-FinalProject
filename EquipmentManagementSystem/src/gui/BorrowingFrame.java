
package gui;

import dao.BorrowTransactionDAO;
import dao.BorrowerDAO;
import dao.EquipmentDAO;
import model.BorrowingTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class BorrowingFrame extends JFrame {

    private final Map<String, Object> loggedInUser;

    private final BorrowTransactionDAO transactionDAO =
            new BorrowTransactionDAO();

    private final BorrowerDAO borrowerDAO = new BorrowerDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public BorrowingFrame(Map<String, Object> loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("Borrowing Transactions");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Borrowing Transactions");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Transaction ID",
            "Borrower",
            "Equipment",
            "Asset Tag",
            "Borrowing Date",
            "Expected Return",
            "Status",
            "Remarks"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(25);

        add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton borrowButton = new JButton("Borrow Equipment");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back to Dashboard");

        buttons.add(borrowButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        borrowButton.addActionListener(e -> borrowEquipment());
        refreshButton.addActionListener(e -> loadTransactions());

        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(loggedInUser).setVisible(true);
        });

        loadTransactions();
    }

    private void loadTransactions() {

        tableModel.setRowCount(0);

        List<Map<String, Object>> transactions =
                transactionDAO.getAllBorrowings();

        for (Map<String, Object> transaction : transactions) {

            tableModel.addRow(new Object[]{
                transaction.get("transaction_id"),
                transaction.get("borrower_name"),
                transaction.get("equipment_name"),
                transaction.get("asset_tag"),
                transaction.get("borrowing_date"),
                transaction.get("expected_return_date"),
                transaction.get("transaction_status"),
                transaction.get("remarks")
            });
        }
    }

    private void borrowEquipment() {

        JComboBox<Choice> borrowerCombo = new JComboBox<>();
        JComboBox<Choice> equipmentCombo = new JComboBox<>();

        // Load active borrowers
        List<Map<String, Object>> borrowers =
                borrowerDAO.getAllBorrowers();

        for (Map<String, Object> borrower : borrowers) {

            if ("ACTIVE".equalsIgnoreCase(
                    String.valueOf(borrower.get("account_status")))) {

                borrowerCombo.addItem(new Choice(
                        Integer.parseInt(
                                borrower.get("borrower_id").toString()
                        ),
                        borrower.get("full_name").toString()
                ));
            }
        }

        // Load available equipment
        List<Map<String, Object>> equipmentList =
                equipmentDAO.getAllEquipment();

        for (Map<String, Object> equipment : equipmentList) {

            if ("AVAILABLE".equalsIgnoreCase(
                    String.valueOf(equipment.get("current_status")))) {

                equipmentCombo.addItem(new Choice(
                        Integer.parseInt(
                                equipment.get("equipment_id").toString()
                        ),
                        equipment.get("equipment_name").toString()
                                + " (" + equipment.get("asset_tag") + ")"
                ));
            }
        }

        if (borrowerCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No active borrowers found. Add an active borrower first."
            );
            return;
        }

        if (equipmentCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No available equipment found."
            );
            return;
        }

        JTextField borrowingDateField =
                new JTextField(LocalDate.now().toString());

        JTextField returnDateField = new JTextField();

        JTextField remarksField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));

        panel.add(new JLabel("Borrower:"));
        panel.add(borrowerCombo);

        panel.add(new JLabel("Equipment:"));
        panel.add(equipmentCombo);

        panel.add(new JLabel("Borrowing Date (YYYY-MM-DD):"));
        panel.add(borrowingDateField);

        panel.add(new JLabel("Expected Return Date (YYYY-MM-DD):"));
        panel.add(returnDateField);

        panel.add(new JLabel("Remarks:"));
        panel.add(remarksField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create Borrowing Transaction",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            Choice selectedBorrower =
                    (Choice) borrowerCombo.getSelectedItem();

            Choice selectedEquipment =
                    (Choice) equipmentCombo.getSelectedItem();

            if (selectedBorrower == null || selectedEquipment == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a borrower and equipment."
                );
                return;
            }

            LocalDate borrowingDate =
                    LocalDate.parse(borrowingDateField.getText().trim());

            LocalDate expectedReturnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            BorrowingTransaction transaction =
                    new BorrowingTransaction();

            transaction.setBorrowerId(selectedBorrower.id);
            transaction.setEquipmentId(selectedEquipment.id);
            transaction.setBorrowingDate(borrowingDate);
            transaction.setExpectedReturnDate(expectedReturnDate);
            transaction.setTransactionStatus("ACTIVE");
            transaction.setRemarks(remarksField.getText().trim());

            boolean success =
                    transactionDAO.addBorrowing(transaction);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Borrowing transaction created successfully!"
                );

                loadTransactions();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to create transaction. Check borrower "
                        + "and equipment availability.",
                        "Borrowing Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date format. Please use YYYY-MM-DD.\n"
                    + "Example: 2026-12-20",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Information",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static class Choice {

        private final int id;
        private final String name;

        public Choice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new BorrowingFrame(new java.util.HashMap<>())
                        .setVisible(true)
        );
    }
}
