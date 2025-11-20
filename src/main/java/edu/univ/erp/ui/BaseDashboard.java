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

/**
 * Base class for all dashboards with common features
 */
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
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            session.logout();
            dispose();
            new LoginWindow().setVisible(true);
        });
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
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
        // Remove all existing components first
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(Ui.Colors.BACKGROUND);

        JPanel header = Ui.createHeader(buildHeaderTitle(), session.getUsername());
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));

        JPanel leading = Ui.headerSection(header, "ui.leading");
        if (leading != null && leading.getComponentCount() > 1) {
            leading.getComponent(1).setFont(Ui.Metrics.FONT_HEADING);
        }

        JPanel trailing = Ui.headerSection(header, "ui.trailing");
        if (trailing != null) {
            JLabel userLabel = new JLabel(session.getUsername());
            userLabel.setFont(Ui.Metrics.FONT_BASE);
            userLabel.setForeground(Ui.Colors.TEXT_MUTED.darker());
            trailing.add(userLabel);
            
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
            // Fallback if trailing section doesn't exist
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

        // Revalidate and repaint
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
        return getTitle() + " – " + name;
    }

    private void updateMaintenanceButtons(boolean maintenanceActive) {
        for (AbstractButton button : maintenanceAwareButtons) {
            Ui.applyMaintenanceState(button, maintenanceActive);
        }
    }
}

