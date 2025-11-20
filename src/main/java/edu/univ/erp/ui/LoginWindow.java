package edu.univ.erp.ui;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.AuthDAO;
import edu.univ.erp.ui.admin.AdminDashboard;
import edu.univ.erp.ui.common.Ui;
import edu.univ.erp.ui.instructor.InstructorDashboard;
import edu.univ.erp.ui.student.StudentDashboard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Login window for the ERP system
 */
public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginWindow() {
        setTitle("University ERP System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Enter key on password field also triggers login
        passwordField.addActionListener(e -> handleLogin());
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Ui.Colors.BACKGROUND);


        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        wrapper.setOpaque(false);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(500, 460));
        card.setMaximumSize(new Dimension(520, 480));

        card.add(createHeaderPanel());
        card.add(Box.createVerticalStrut(16));
        card.add(createTitleSection());
        card.add(Box.createVerticalStrut(24));
        card.add(createFormSection());

        wrapper.add(card, new GridBagConstraints());
        add(wrapper, BorderLayout.CENTER);
    }

    private JComponent createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel nameLine1 = new JLabel("INDRAPRASTHA INSTITUTE OF");
        nameLine1.setFont(nameLine1.getFont().deriveFont(Font.BOLD, 16f));
        nameLine1.setForeground(new Color(73, 79, 87));
        nameLine1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLine2 = new JLabel("INFORMATION TECHNOLOGY DELHI");
        nameLine2.setFont(nameLine2.getFont().deriveFont(Font.BOLD, 16f));
        nameLine2.setForeground(new Color(52, 161, 161));
        nameLine2.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(24));
        panel.add(nameLine1);
        panel.add(nameLine2);
        panel.add(Box.createVerticalStrut(12));
        return panel;
    }

    private JComponent createTitleSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        JLabel title = new JLabel("Welcome back");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(Ui.Colors.TEXT_HEADING);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Sign in with your ERP credentials");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);
        return panel;
    }

    private JComponent createFormSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setMaximumSize(new Dimension(400, 240));

        JLabel uLabel = new JLabel("Username");
        uLabel.setFont(uLabel.getFont().deriveFont(Font.BOLD, 12f));
        uLabel.setForeground(Ui.Colors.TEXT_HEADING);
        uLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setPreferredSize(new Dimension(340, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.styleTextField(usernameField);

        JLabel pLabel = new JLabel("Password");
        pLabel.setFont(pLabel.getFont().deriveFont(Font.BOLD, 12f));
        pLabel.setForeground(Ui.Colors.TEXT_HEADING);
        pLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setPreferredSize(new Dimension(340, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.styleTextField(passwordField);

        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setPreferredSize(new Dimension(340, 46));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        Ui.stylePrimaryButton(loginButton);

        panel.add(uLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(pLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(18));
        panel.add(loginButton);
        return panel;
    }

    // Demo credentials section intentionally removed for a cleaner minimal login

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Show loading
        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        // Perform authentication (run in background to avoid blocking UI)
        new Thread(() -> {
            try {
                AuthDAO.AuthResult result = AuthDAO.authenticate(username, password);

                SwingUtilities.invokeLater(() -> {
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");

                    if (result.isSuccess()) {
                        // Start session
                        Session.getInstance().login(result.getUserId(), result.getUsername(), result.getRole());

                        // Open appropriate dashboard
                        openDashboard(result.getRole());
                        dispose(); // Close login window
                    } else {
                        JOptionPane.showMessageDialog(this,
                            result.getMessage(),
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                    JOptionPane.showMessageDialog(this,
                        "An error occurred: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void openDashboard(edu.univ.erp.domain.UserRole role) {
        JFrame dashboard = null;
        switch (role) {
            case STUDENT:
                dashboard = new StudentDashboard();
                break;
            case INSTRUCTOR:
                dashboard = new InstructorDashboard();
                break;
            case ADMIN:
                dashboard = new AdminDashboard();
                break;
        }

        if (dashboard != null) {
            dashboard.setVisible(true);
        }
    }
}

