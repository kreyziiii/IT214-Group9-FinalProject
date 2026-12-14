
package gui;

import dao.EquipmentDAO;
import dao.BorrowerDAO;
import dao.BorrowTransactionDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.sql.Date;
import java.util.List;
import java.util.Map;

public class DashboardFrame extends JFrame {

    private final Map<String, Object> loggedInUser;

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final BorrowerDAO borrowerDAO = new BorrowerDAO();
    private final BorrowTransactionDAO borrowingDAO =
            new BorrowTransactionDAO();

    private JLabel equipmentCount;
    private JLabel borrowerCount;
    private JLabel borrowedCount;
    private JLabel overdueCount;

    private DefaultTableModel tableModel;

    public DashboardFrame(Map<String, Object> user) {

        this.loggedInUser = user;

        setTitle("Equipment Management System - Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createDashboard();
        loadDashboardData();
    }

    private void createDashboard() {

        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(31, 55, 85));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel systemTitle = new JLabel("EQUIPMENT SYSTEM");
        systemTitle.setForeground(Color.WHITE);
        systemTitle.setFont(new Font("Arial", Font.BOLD, 16));
        systemTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(systemTitle);
        sidebar.add(Box.createVerticalStrut(35));

        addSidebarButton(sidebar, "Dashboard");
        addSidebarButton(sidebar, "Equipment");
        addSidebarButton(sidebar, "Borrowers");
        addSidebarButton(sidebar, "Borrowing");
        addSidebarButton(sidebar, "Returns");

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        styleSidebarButton(logoutButton);
        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // MAIN CONTENT
        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(31, 55, 85));

        String fullName = String.valueOf(
                loggedInUser.get("full_name"));

        JLabel welcome = new JLabel("Welcome, " + fullName);
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(heading, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // CENTER CONTENT
        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setOpaque(false);

        // SUMMARY CARDS
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        cardsPanel.setOpaque(false);

        equipmentCount = createSummaryCard(
                cardsPanel, "Total Equipment");

        borrowerCount = createSummaryCard(
                cardsPanel, "Total Borrowers");

        borrowedCount = createSummaryCard(
                cardsPanel, "Currently Borrowed");

        overdueCount = createSummaryCard(
                cardsPanel, "Overdue Items");

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // RECENT TRANSACTIONS
        JPanel transactionPanel = new JPanel(new BorderLayout(10, 12));
        transactionPanel.setBackground(Color.WHITE);
        transactionPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel transactionTitle =
                new JLabel("Recent Borrowing Transactions");

        transactionTitle.setFont(
                new Font("Arial", Font.BOLD, 18));

        String[] columns = {
            "ID",
            "Borrower",
            "Equipment",
            "Borrowing Date",
            "Expected Return",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(30);
        transactionTable.setFont(
                new Font("Arial", Font.PLAIN, 12));

        transactionTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane =
                new JScrollPane(transactionTable);

        transactionPanel.add(
                transactionTitle, BorderLayout.NORTH);

        transactionPanel.add(
                scrollPane, BorderLayout.CENTER);

        centerPanel.add(
                transactionPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JLabel createSummaryCard(
            JPanel parent, String title) {

        JPanel card = new JPanel(new BorderLayout(5, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)),
                        BorderFactory.createEmptyBorder(
                                18, 15, 18, 15)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 13));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(
                new Color(31, 55, 85));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        parent.add(card);

        return valueLabel;
    }

    private void addSidebarButton(
            JPanel sidebar, String text) {

        JButton button = new JButton(text);
        styleSidebarButton(button);

        button.addActionListener(e -> {

    if (text.equals("Dashboard")) {
        loadDashboardData();

    } else if (text.equals("Equipment")) {
        dispose();
        new EquipmentFrame(loggedInUser).setVisible(true);
    } else if (text.equals("Borrowers")) {
        dispose();
        new BorrowerFrame(loggedInUser).setVisible(true);
    } else if (text.equals("Borrowing")) {
        dispose();
    new BorrowingFrame(loggedInUser).setVisible(true);
    } else if (text.equals("Returns")) {
    dispose();
    new ReturnFrame(loggedInUser).setVisible(true);
    } else if (text.equals("Equipment Status")) {
    dispose();
    new EquipmentStatusFrame(loggedInUser).setVisible(true);

    } else {
        JOptionPane.showMessageDialog(
                this,
                text + " module will be connected next.",
                "Module Navigation",
                JOptionPane.INFORMATION_MESSAGE);
    }
});

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private void styleSidebarButton(JButton button) {

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(190, 42));
        button.setPreferredSize(new Dimension(190, 42));
        button.setBackground(new Color(45, 72, 105));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // LOAD INFORMATION FROM MYSQL
    private void loadDashboardData() {

        try {

            List<Map<String, Object>> equipment =
                    equipmentDAO.getAllEquipment();

            List<Map<String, Object>> borrowers =
                    borrowerDAO.getAllBorrowers();

            List<Map<String, Object>> transactions =
                    borrowingDAO.getAllBorrowings();

            int borrowed = 0;
            int overdue = 0;

            tableModel.setRowCount(0);

            for (Map<String, Object> transaction : transactions) {

                String status = String.valueOf(
                        transaction.get("transaction_status"));

                Object expectedDate =
                        transaction.get("expected_return_date");

                boolean isActive = "ACTIVE".equalsIgnoreCase(status);

                if (isActive) {
                    borrowed++;

                    if (expectedDate instanceof Date) {

                        Date sqlDate = (Date) expectedDate;

                        if (sqlDate.toLocalDate().isBefore(
                                LocalDate.now())) {
                            overdue++;
                        }
                    }
                }
            }

            equipmentCount.setText(
                    String.valueOf(equipment.size()));

            borrowerCount.setText(
                    String.valueOf(borrowers.size()));

            borrowedCount.setText(
                    String.valueOf(borrowed));

            overdueCount.setText(
                    String.valueOf(overdue));

            // Show the latest transactions first.
            int displayed = 0;

            for (Map<String, Object> transaction : transactions) {

                if (displayed >= 10) {
                    break;
                }

                tableModel.addRow(new Object[] {
                    transaction.get("transaction_id"),
                    transaction.get("borrower_name"),
                    transaction.get("equipment_name"),
                    transaction.get("borrowing_date"),
                    transaction.get("expected_return_date"),
                    transaction.get("transaction_status")
                });

                displayed++;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load dashboard data: "
                            + e.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
