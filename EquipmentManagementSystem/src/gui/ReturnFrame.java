
package gui;

import dao.ReturnDAO;
import dao.BorrowTransactionDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ReturnFrame extends JFrame {

    private final Map<String, Object> loggedInUser;

    private final ReturnDAO returnDAO = new ReturnDAO();
    private final BorrowTransactionDAO transactionDAO =
            new BorrowTransactionDAO();

    private JTable returnTable;
    private DefaultTableModel tableModel;

    public ReturnFrame(Map<String, Object> loggedInUser) {

        this.loggedInUser = loggedInUser;

        setTitle("Returns Management");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Returns Management");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Return ID",
            "Transaction ID",
            "Borrower",
            "Equipment",
            "Asset Tag",
            "Return Date",
            "Condition",
            "Remarks"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        returnTable = new JTable(tableModel);
        returnTable.setRowHeight(25);

        add(new JScrollPane(returnTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton recordButton = new JButton("Record Return");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back to Dashboard");

        buttons.add(recordButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        recordButton.addActionListener(e -> recordReturn());
        refreshButton.addActionListener(e -> loadReturns());

        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(loggedInUser).setVisible(true);
        });

        loadReturns();
    }

    private void loadReturns() {

        tableModel.setRowCount(0);

        List<Map<String, Object>> returns =
                returnDAO.getAllReturns();

        for (Map<String, Object> record : returns) {

            tableModel.addRow(new Object[]{
                record.get("return_id"),
                record.get("transaction_id"),
                record.get("borrower_name"),
                record.get("equipment_name"),
                record.get("asset_tag"),
                record.get("actual_return_date"),
                record.get("condition_on_return"),
                record.get("return_remarks")
            });
        }
    }

    private void recordReturn() {

        JComboBox<Choice> transactionCombo = new JComboBox<>();

        // Get borrowing transactions
        List<Map<String, Object>> transactions =
                transactionDAO.getAllBorrowings();

        // Only show ACTIVE transactions
        for (Map<String, Object> transaction : transactions) {

            if ("ACTIVE".equalsIgnoreCase(
                    String.valueOf(
                            transaction.get("transaction_status")
                    ))) {

                String description =
                        "Transaction #" + transaction.get("transaction_id")
                        + " - " + transaction.get("borrower_name")
                        + " - " + transaction.get("equipment_name");

                transactionCombo.addItem(new Choice(
                        Integer.parseInt(
                                transaction.get("transaction_id").toString()
                        ),
                        description
                ));
            }
        }

        if (transactionCombo.getItemCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no active borrowing transactions to return."
            );

            return;
        }

        JTextField returnDateField =
                new JTextField(LocalDate.now().toString());

        JComboBox<String> conditionCombo = new JComboBox<>(
                new String[]{
                    "GOOD",
                    "FAIR",
                    "DAMAGED",
                    "NEEDS_REPAIR"
                }
        );

        JTextField remarksField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));

        panel.add(new JLabel("Borrowing Transaction:"));
        panel.add(transactionCombo);

        panel.add(new JLabel("Actual Return Date (YYYY-MM-DD):"));
        panel.add(returnDateField);

        panel.add(new JLabel("Condition Upon Return:"));
        panel.add(conditionCombo);

        panel.add(new JLabel("Return Remarks:"));
        panel.add(remarksField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Record Equipment Return",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            Choice selectedTransaction =
                    (Choice) transactionCombo.getSelectedItem();

            if (selectedTransaction == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a transaction."
                );
                return;
            }

            LocalDate actualReturnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            String condition =
                    conditionCombo.getSelectedItem().toString();

            String remarks = remarksField.getText().trim();

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to record this return?",
                    "Confirm Return",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = returnDAO.addReturn(
                    selectedTransaction.id,
                    actualReturnDate,
                    condition,
                    remarks
            );

            if (success) {

                String equipmentStatus =
                        condition.equals("DAMAGED")
                        || condition.equals("NEEDS_REPAIR")
                        ? "MAINTENANCE"
                        : "AVAILABLE";

                JOptionPane.showMessageDialog(
                        this,
                        "Return recorded successfully!\n"
                        + "Equipment status: " + equipmentStatus
                );

                loadReturns();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to record return. The transaction may "
                        + "already have been returned.",
                        "Return Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date format. Please use YYYY-MM-DD.",
                    "Invalid Date",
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
        private final String description;

        public Choice(int id, String description) {
            this.id = id;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new ReturnFrame(new java.util.HashMap<>())
                        .setVisible(true)
        );
    }
}
