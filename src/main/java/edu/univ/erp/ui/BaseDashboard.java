package edu.univ.erp.ui;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.auth.Session;
import edu.univ.erp.ui.common.Ui;

import javax.swing.*;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import edu.univ.erp.service.CommonService;

// base dashboard class
public abstract class BaseDashboard extends JFrame {
    protected final Session session;
    protected JPanel maintenanceBanner;
    protected JMenuBar menuBar;
    private final List<AbstractButton> maintenanceAwareButtons = new ArrayList<>();

    protected static final class SemesterOption {
        private final String label;
        private final String value;

        SemesterOption(String label, String value) {
            this.label = label;
            this.value = value;
        }

        public String value() {
            return value;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    protected static final SemesterOption[] SEMESTER_OPTIONS = new SemesterOption[]{
        new SemesterOption("Monsoon", "FALL"),
        new SemesterOption("Winter", "SPRING")
    };

    protected static final int DEFAULT_YEAR = CommonService.getDefaultAcademicYear();

    protected static SemesterOption defaultSemesterOption() {
        return SEMESTER_OPTIONS[0];
    }

    protected static SemesterOption optionForValue(String value) {
        for (SemesterOption option : SEMESTER_OPTIONS) {
            if (option.value.equalsIgnoreCase(value)) {
                return option;
            }
        }
        return defaultSemesterOption();
    }

    protected static int initialAcademicYear() {
        return DEFAULT_YEAR;
    }

    protected static int minimumAcademicYear() {
        return DEFAULT_YEAR - 1;
    }

    protected static int maximumAcademicYear() {
        return DEFAULT_YEAR + 4;
    }

    protected static void configureYearSpinner(JSpinner spinner, int preferredWidth) {
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "####");
        spinner.setEditor(editor);
        JFormattedTextField textField = editor.getTextField();
        if (textField.getFormatter() instanceof NumberFormatter) {
            NumberFormatter formatter = (NumberFormatter) textField.getFormatter();
            formatter.setAllowsInvalid(false);
            formatter.setCommitsOnValidEdit(true);
            if (formatter.getFormat() instanceof DecimalFormat) {
                DecimalFormat decimalFormat = (DecimalFormat) formatter.getFormat();
                decimalFormat.setGroupingUsed(false);
            }
        }
        Ui.styleTextField(textField);
        textField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        textField.setOpaque(true);
        textField.setBackground(Ui.Colors.CARD);
        textField.setForeground(Ui.Colors.TEXT_BODY);
        Ui.styleSpinner(spinner);
        spinner.setPreferredSize(new Dimension(preferredWidth, 38));
        spinner.putClientProperty("JComponent.roundRect", true);
    }

    public BaseDashboard(String title) {
        this.session = Session.getInstance();
        setTitle(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setLocationRelativeTo(null);

        initMaintenanceBanner();
        initMenuBar();
        initComponents();
        updateMaintenanceBanner();
        getContentPane().setBackground(Ui.Colors.BACKGROUND);
    }

    private void initMaintenanceBanner() {
        maintenanceBanner = Ui.createMaintenanceBanner();
    }

    private void initMenuBar() {
        menuBar = new JMenuBar();
        
        // file menu
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem changePasswordItem = new JMenuItem("Change Password");
        changePasswordItem.setMnemonic('P');
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        fileMenu.add(changePasswordItem);
        
        fileMenu.addSeparator();
        
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setMnemonic('L');
        logoutItem.addActionListener(e -> {
            session.logout();
            dispose();
            new LoginWindow().setVisible(true);
        });
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(450, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Ui.Colors.BACKGROUND);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BorderLayout(12, 12));

        JLabel heading = new JLabel("Change Password");
        heading.setFont(Ui.Metrics.FONT_HEADING);
        heading.setForeground(Ui.Colors.TEXT_HEADING);
        
        JLabel subtitle = new JLabel("Enter your current password and choose a new one.");
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setFont(Ui.Metrics.FONT_BASE);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JPasswordField currentPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        
        Ui.styleTextField(currentPasswordField);
        Ui.styleTextField(newPasswordField);
        Ui.styleTextField(confirmPasswordField);
        
        currentPasswordField.setPreferredSize(new Dimension(300, 38));
        newPasswordField.setPreferredSize(new Dimension(300, 38));
        confirmPasswordField.setPreferredSize(new Dimension(300, 38));

        addFormRow(form, gbc, 0, "Current Password", currentPasswordField);
        addFormRow(form, gbc, 1, "New Password", newPasswordField);
        addFormRow(form, gbc, 2, "Confirm New Password", confirmPasswordField);

        JButton cancelBtn = new JButton("Cancel");
        Ui.styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton changeBtn = new JButton("Change Password");
        Ui.stylePrimaryButton(changeBtn);
        changeBtn.addActionListener(e -> {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, 
                    "All fields are required.", 
                    "Validation", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, 
                    "New password and confirmation do not match.", 
                    "Validation", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            var result = edu.univ.erp.service.CommonService.changePassword(currentPassword, newPassword);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(dialog, 
                    result.getMessage(), 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, 
                    result.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.add(cancelBtn);
        footer.add(changeBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        dialog.add(card, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setForeground(Ui.Colors.TEXT_HEADING);
        label.setFont(Ui.Metrics.FONT_BASE);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    protected void updateMaintenanceBanner() {
        String message = AccessControl.getMaintenanceMessage();
        boolean maintenanceActive = message != null;
        maintenanceBanner.setVisible(maintenanceActive);
        if (maintenanceActive && maintenanceBanner.getComponentCount() > 1) {
            Component component = maintenanceBanner.getComponent(1);
            if (component instanceof JLabel) {
                ((JLabel) component).setText("Maintenance mode: System is read-only for students & instructors");
            }
        }
        maintenanceBanner.revalidate();
        maintenanceBanner.repaint();
        updateMaintenanceButtons(maintenanceActive && !session.isAdmin());
    }

    protected void registerMaintenanceAwareButton(AbstractButton button) {
        if (!maintenanceAwareButtons.contains(button)) {
            maintenanceAwareButtons.add(button);
        }
    }

    protected abstract void initComponents();

    protected void layoutMaintenanceBanner(JPanel contentPanel) {
        // clear existing components
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(Ui.Colors.BACKGROUND);

        String dashboardTitle = getTitle();
        String avatarText = dashboardTitle != null && !dashboardTitle.isBlank() 
            ? dashboardTitle.substring(0, 1) 
            : "U";
        JPanel header = Ui.createHeader(buildHeaderTitle(), avatarText);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel leading = Ui.headerSection(header, "ui.leading");
        if (leading != null && leading.getComponentCount() > 1) {
            leading.getComponent(1).setFont(Ui.Metrics.FONT_HEADING);
        }

        JPanel trailing = Ui.headerSection(header, "ui.trailing");
        if (trailing != null) {
            JButton logoutButton = new JButton("Logout");
            Ui.styleDangerButton(logoutButton);
            logoutButton.setMnemonic('L');
            logoutButton.setToolTipText("Log out of the application");
            logoutButton.addActionListener(e -> {
                session.logout();
                dispose();
                new LoginWindow().setVisible(true);
            });
            trailing.add(logoutButton);
        } else {
            // fallback
            JButton logoutButton = new JButton("Logout");
            Ui.styleDangerButton(logoutButton);
            logoutButton.setMnemonic('L');
            logoutButton.setToolTipText("Log out of the application");
            logoutButton.addActionListener(e -> {
                session.logout();
                dispose();
                new LoginWindow().setVisible(true);
            });
            header.add(logoutButton, BorderLayout.EAST);
        }

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        maintenanceBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        maintenanceBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, maintenanceBanner.getPreferredSize().height));
        north.add(maintenanceBanner, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        JPanel card = Ui.createContentCard();
        card.add(contentPanel, BorderLayout.CENTER);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        centerWrapper.setOpaque(false);
        centerWrapper.add(card, BorderLayout.CENTER);

        add(centerWrapper, BorderLayout.CENTER);

        // refresh
        revalidate();
        repaint();
    }

    protected JPanel wrapInCard(JComponent component) {
        JPanel card = Ui.createContentCard();
        card.add(component, BorderLayout.CENTER);
        return card;
    }

    private String buildHeaderTitle() {
        String name = session.getUsername();
        if (name == null || name.isBlank()) {
            return getTitle();
        }
        return getTitle() + " - " + name;
    }

    private void updateMaintenanceButtons(boolean maintenanceActive) {
        for (AbstractButton button : maintenanceAwareButtons) {
            Ui.applyMaintenanceState(button, maintenanceActive);
        }
    }
}

