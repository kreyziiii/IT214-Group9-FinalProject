
package gui;

import dao.UserDAO;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    private UserDAO userDAO;

    public LoginFrame() {

        userDAO = new UserDAO();

        setTitle("Equipment Management System - Login");
        setSize(500, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createLoginUI();
    }

    private void createLoginUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(31, 55, 85));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel titleLabel = new JLabel("EQUIPMENT MANAGEMENT SYSTEM");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("School Equipment Borrowing System");
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        // Login form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 45, 25, 45));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JLabel loginTitle = new JLabel("Administrator Login");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 19));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(loginTitle, gbc);

        gbc.gridwidth = 1;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 1;

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(280, 35));
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 3;

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;

        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(280, 35));
        formPanel.add(passwordField, gbc);

        // Login button
        gbc.gridx = 0;
        gbc.gridy = 5;

        loginButton = new JButton("LOGIN");
        loginButton.setPreferredSize(new Dimension(280, 40));
        loginButton.setBackground(new Color(31, 55, 85));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);

        formPanel.add(loginButton, gbc);

        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());

        // Footer
        JLabel footerLabel = new JLabel(
                "IT214 - Equipment Management System");

        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLabel.setForeground(Color.GRAY);
        footerLabel.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footerLabel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void login() {

        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        try {
            if (username.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your username and password.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            loginButton.setEnabled(false);

            Map<String, Object> user =
                    userDAO.login(username, password);

            if (user != null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome, " + user.get("full_name") + "!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                DashboardFrame dashboard = new DashboardFrame(user);
                dashboard.setVisible(true);
                this.dispose();
            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } finally {

            java.util.Arrays.fill(passwordChars, '\0');
            passwordField.setText("");
            loginButton.setEnabled(true);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
