
package gui;

import dao.EquipmentDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class EquipmentStatusFrame extends JFrame {

    private final Map<String, Object> loggedInUser;
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    private JTable equipmentTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel borrowedLabel;
    private JLabel maintenanceLabel;

    public EquipmentStatusFrame(Map<String, Object> loggedInUser) {

        this.loggedInUser = loggedInUser;

        setTitle("Equipment Status");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Equipment Status Monitoring");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        add(heading, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 4, 10, 10)
        );

        totalLabel = new JLabel("Total: 0", SwingConstants.CENTER);
        availableLabel = new JLabel("Available: 0", SwingConstants.CENTER);
        borrowedLabel = new JLabel("Borrowed: 0", SwingConstants.CENTER);
        maintenanceLabel = new JLabel("Maintenance: 0", SwingConstants.CENTER);

        JLabel[] labels = {
            totalLabel, availableLabel,
            borrowedLabel, maintenanceLabel
        };

        for (JLabel label : labels) {
            label.setFont(new Font("Arial", Font.BOLD, 16));
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            summaryPanel.add(label);
        }

        String[] columns = {
            "ID",
            "Asset Tag",
            "Equipment Name",
            "Category",
            "Serial Number",
            "Current Status",
            "Condition"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);
        equipmentTable.setRowHeight(25);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        equipmentTable.setRowSorter(sorter);

        JTextField searchField = new JTextField(20);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            private void filter() {
                String text = searchField.getText().trim();

                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                            RowFilter.regexFilter(
                                    "(?i)" + java.util.regex.Pattern.quote(text)
                            )
                    );
                }
            }

            @Override
            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                filter();
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search Equipment:"));
        searchPanel.add(searchField);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(searchPanel, BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(equipmentTable), BorderLayout.SOUTH);

        // Give the table most of the available vertical space.
        centerPanel.add(new JScrollPane(equipmentTable), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back to Dashboard");

        bottomPanel.add(refreshButton);
        bottomPanel.add(backButton);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadEquipment());

        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(loggedInUser).setVisible(true);
        });

        loadEquipment();
    }

    private void loadEquipment() {

        tableModel.setRowCount(0);

        int total = 0;
        int available = 0;
        int borrowed = 0;
        int maintenance = 0;

        List<Map<String, Object>> equipmentList =
                equipmentDAO.getAllEquipment();

        for (Map<String, Object> equipment : equipmentList) {

            String status = String.valueOf(
                    equipment.get("current_status")
            );

            if ("AVAILABLE".equalsIgnoreCase(status)) {
                available++;
            } else if ("BORROWED".equalsIgnoreCase(status)) {
                borrowed++;
            } else if ("MAINTENANCE".equalsIgnoreCase(status)) {
                maintenance++;
            }

            total++;

            tableModel.addRow(new Object[]{
                equipment.get("equipment_id"),
                equipment.get("asset_tag"),
                equipment.get("equipment_name"),
                equipment.get("category"),
                equipment.get("serial_number"),
                status,
                equipment.get("condition_status")
            });
        }

        totalLabel.setText("Total: " + total);
        availableLabel.setText("Available: " + available);
        borrowedLabel.setText("Borrowed: " + borrowed);
        maintenanceLabel.setText("Maintenance: " + maintenance);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new EquipmentStatusFrame(new java.util.HashMap<>())
                        .setVisible(true)
        );
    }
}
