package edu.univ.erp.ui.admin;

import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.UserRole;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.ui.BaseDashboard;
import edu.univ.erp.ui.common.Ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

/**
 * Admin Dashboard
 */
public class AdminDashboard extends BaseDashboard {
    private static final String[] STUDENT_PROGRAMS = {
        "CSE", "CSD", "CSSS", "CSAM", "CSB", "CSAI", "ECE", "EVE"
    };

    private JTabbedPane tabbedPane;
    private JTable usersTable;
    private JTable coursesTable;
    private JTable sectionsTable;
    private DefaultTableModel usersModel;
    private DefaultTableModel coursesModel;
    private DefaultTableModel sectionsModel;
    private TableRowSorter<DefaultTableModel> usersSorter;
    private TableRowSorter<DefaultTableModel> coursesSorter;
    private TableRowSorter<DefaultTableModel> sectionsSorter;
    private JComboBox<SemesterOption> semesterCombo;
    private JSpinner yearSpinner;
    private JCheckBox maintenanceCheckbox;
    private JTextField dropDeadlineField;

    private String currentSemester = defaultSemesterOption().value();
    private int currentYear = initialAcademicYear();

    public AdminDashboard() {
        super("Admin Dashboard");
        setVisible(true);
    }

    @Override
    protected void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder());
        tabbedPane.setFont(Ui.Metrics.FONT_SUBHEADING);

        tabbedPane.addTab("Users", buildUsersTab());
        tabbedPane.addTab("Courses", buildCoursesTab());
        tabbedPane.addTab("Sections", buildSectionsTab());
        tabbedPane.addTab("Maintenance", buildMaintenanceTab());

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        container.add(tabbedPane, BorderLayout.CENTER);

        layoutMaintenanceBanner(container);

        SwingUtilities.invokeLater(() -> {
            refreshUsers();
            refreshCourses();
            refreshSections();
            updateMaintenanceCheckbox();
        });
    }

    private JComponent buildUsersTab() {
        usersModel = new DefaultTableModel(new Object[]{"User ID", "Username", "Role", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(usersModel);
        Ui.beautifyTable(usersTable);
        usersSorter = new TableRowSorter<>(usersModel);
        usersTable.setRowSorter(usersSorter);

        JTextField searchField = Ui.createSearchField("Search users");
        attachSearchFilter(searchField, usersSorter);

        JLabel heading = createHeadingLabel("User directory");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(searchField, BorderLayout.CENTER);

        JButton addUserBtn = new JButton("Add User");
        Ui.stylePrimaryButton(addUserBtn);
        addUserBtn.setMnemonic('A');
        addUserBtn.setToolTipText("Add a new user (Alt+A)");
        addUserBtn.addActionListener(e -> showAddUserDialog());
        registerMaintenanceAwareButton(addUserBtn);

        JButton editUserBtn = new JButton("Edit User");
        Ui.styleSecondaryButton(editUserBtn);
        editUserBtn.setMnemonic('E');
        editUserBtn.setToolTipText("Edit selected user (Alt+E)");
        editUserBtn.addActionListener(e -> showEditUserDialog());
        registerMaintenanceAwareButton(editUserBtn);

        JButton unlockUserBtn = new JButton("Unlock User");
        Ui.styleSecondaryButton(unlockUserBtn);
        unlockUserBtn.setMnemonic('U');
        unlockUserBtn.setToolTipText("Unlock selected user account (Alt+U)");
        unlockUserBtn.addActionListener(e -> unlockSelectedUser());
        registerMaintenanceAwareButton(unlockUserBtn);

        JButton deleteUserBtn = new JButton("Delete User");
        Ui.styleDangerButton(deleteUserBtn);
        deleteUserBtn.setMnemonic('D');
        deleteUserBtn.setToolTipText("Delete selected user (Alt+D)");
        deleteUserBtn.addActionListener(e -> deleteSelectedUser());
        registerMaintenanceAwareButton(deleteUserBtn);

        JPanel actions = createActionBar();
        actions.add(deleteUserBtn);
        actions.add(unlockUserBtn);
        actions.add(editUserBtn);
        actions.add(addUserBtn);

        JScrollPane scrollPane = createScrollPane(usersTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JComponent buildCoursesTab() {
        coursesModel = new DefaultTableModel(new Object[]{"Code", "Title", "Credits", "Allowed Branches"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(coursesModel);
        Ui.beautifyTable(coursesTable);
        coursesSorter = new TableRowSorter<>(coursesModel);
        coursesTable.setRowSorter(coursesSorter);

        JTextField searchField = Ui.createSearchField("Search courses");
        attachSearchFilter(searchField, coursesSorter);

        JLabel heading = createHeadingLabel("Course catalogue");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(searchField, BorderLayout.CENTER);

        JButton deleteCourseBtn = new JButton("Delete Course");
        Ui.styleSecondaryButton(deleteCourseBtn);
        deleteCourseBtn.setMnemonic('D');
        deleteCourseBtn.setToolTipText("Remove selected course (Alt+D)");
        deleteCourseBtn.addActionListener(e -> deleteSelectedCourse());
        registerMaintenanceAwareButton(deleteCourseBtn);

        JButton addCourseBtn = new JButton("Add Course");
        Ui.stylePrimaryButton(addCourseBtn);
        addCourseBtn.setMnemonic('N');
        addCourseBtn.setToolTipText("Create a new course (Alt+N)");
        addCourseBtn.addActionListener(e -> showAddCourseDialog());
        registerMaintenanceAwareButton(addCourseBtn);

        JPanel actions = createActionBar();
        actions.add(deleteCourseBtn);
        actions.add(addCourseBtn);

        JScrollPane scrollPane = createScrollPane(coursesTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JComponent buildSectionsTab() {
        sectionsModel = new DefaultTableModel(new Object[]{
            "Section ID", "Course Code", "Instructor", "Day/Time", "Room", "Capacity", "Available"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sectionsTable = new JTable(sectionsModel);
        Ui.beautifyTable(sectionsTable);
        DefaultTableCellRenderer numberRenderer = new DefaultTableCellRenderer();
        numberRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        sectionsTable.getColumnModel().getColumn(5).setCellRenderer(numberRenderer);
        sectionsTable.getColumnModel().getColumn(6).setCellRenderer(numberRenderer);
        sectionsSorter = new TableRowSorter<>(sectionsModel);
        sectionsTable.setRowSorter(sectionsSorter);

        JTextField searchField = Ui.createSearchField("Search sections");
        attachSearchFilter(searchField, sectionsSorter);

        JLabel heading = createHeadingLabel("Sections overview");

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);

        semesterCombo = new JComboBox<>(SEMESTER_OPTIONS);
        semesterCombo.setSelectedItem(optionForValue(currentSemester));
        semesterCombo.addActionListener(e -> {
            SemesterOption option = (SemesterOption) semesterCombo.getSelectedItem();
            if (option != null) {
                currentSemester = option.value();
                refreshSections();
            }
        });
        Ui.styleFilterPill(semesterCombo);
        semesterCombo.setPreferredSize(new Dimension(150, 32));
        semesterCombo.setToolTipText("Select semester");
        filters.add(semesterCombo);

        int minYear = minimumAcademicYear();
        int maxYear = maximumAcademicYear();
        int initialYear = Math.max(minYear, Math.min(maxYear, currentYear));
        yearSpinner = new JSpinner(new SpinnerNumberModel(initialYear, minYear, maxYear, 1));
        configureYearSpinner(yearSpinner, 120);
        yearSpinner.addChangeListener(e -> {
            currentYear = (Integer) yearSpinner.getValue();
            refreshSections();
        });
        yearSpinner.setToolTipText("Select academic year");
        filters.add(yearSpinner);

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        JPanel headingContainer = new JPanel(new BorderLayout(8, 0));
        headingContainer.setOpaque(false);
        headingContainer.add(heading, BorderLayout.WEST);
        headingContainer.add(searchField, BorderLayout.CENTER);
        header.add(headingContainer, BorderLayout.CENTER);
        header.add(filters, BorderLayout.EAST);

        JButton addSectionBtn = new JButton("Add Section");
        Ui.stylePrimaryButton(addSectionBtn);
        addSectionBtn.setMnemonic('S');
        addSectionBtn.setToolTipText("Create a new section (Alt+S)");
        addSectionBtn.addActionListener(e -> showAddSectionDialog());
        registerMaintenanceAwareButton(addSectionBtn);

        JButton assignInstructorBtn = new JButton("Assign Instructor");
        Ui.styleSecondaryButton(assignInstructorBtn);
        assignInstructorBtn.setMnemonic('I');
        assignInstructorBtn.setToolTipText("Assign instructor to selected section (Alt+I)");
        assignInstructorBtn.addActionListener(e -> showAssignInstructorDialog());
        registerMaintenanceAwareButton(assignInstructorBtn);

        JPanel actions = createActionBar();
        actions.add(assignInstructorBtn);
        actions.add(addSectionBtn);

        JScrollPane scrollPane = createScrollPane(sectionsTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JComponent buildMaintenanceTab() {
        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);

        JLabel heading = createHeadingLabel("System Settings");
        JLabel subtitle = new JLabel("Manage system-wide settings and maintenance mode.");
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setFont(Ui.Metrics.FONT_BASE);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        inner.add(header, BorderLayout.NORTH);

        // maintenance mode section
        JPanel maintenancePanel = new JPanel(new BorderLayout(12, 12));
        maintenancePanel.setOpaque(false);
        maintenancePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Maintenance Mode"),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        maintenanceCheckbox = new JCheckBox("Enable maintenance mode (students & instructors become read-only)");
        maintenanceCheckbox.setOpaque(false);
        maintenanceCheckbox.setFont(Ui.Metrics.FONT_BASE);
        maintenanceCheckbox.setForeground(Ui.Colors.TEXT_BODY);
        maintenanceCheckbox.setMnemonic('M');
        maintenanceCheckbox.setToolTipText("Toggle read-only mode for non-admin users");
        maintenanceCheckbox.addActionListener(e -> toggleMaintenanceMode());
        maintenancePanel.add(maintenanceCheckbox, BorderLayout.CENTER);

        // drop deadline section
        JPanel deadlinePanel = new JPanel(new BorderLayout(12, 12));
        deadlinePanel.setOpaque(false);
        deadlinePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Course Drop Deadline"),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel deadlineForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        deadlineForm.setOpaque(false);

        JLabel deadlineLabel = new JLabel("Deadline (YYYY-MM-DD):");
        deadlineLabel.setFont(Ui.Metrics.FONT_BASE);
        deadlineForm.add(deadlineLabel);

        dropDeadlineField = new JTextField(12);
        Ui.styleTextField(dropDeadlineField);
        dropDeadlineField.setToolTipText("Enter deadline date in YYYY-MM-DD format (e.g., 2025-12-15)");
        deadlineForm.add(dropDeadlineField);

        JButton setDeadlineBtn = new JButton("Set Deadline");
        Ui.stylePrimaryButton(setDeadlineBtn);
        setDeadlineBtn.setMnemonic('S');
        setDeadlineBtn.addActionListener(e -> setDropDeadline());
        deadlineForm.add(setDeadlineBtn);

        JButton refreshDeadlineBtn = new JButton("Refresh");
        Ui.styleSecondaryButton(refreshDeadlineBtn);
        refreshDeadlineBtn.setMnemonic('F');
        refreshDeadlineBtn.addActionListener(e -> updateDropDeadlineField());
        deadlineForm.add(refreshDeadlineBtn);

        deadlinePanel.add(deadlineForm, BorderLayout.CENTER);

        JLabel deadlineHelp = new JLabel("Students cannot drop courses after this date.");
        deadlineHelp.setForeground(Ui.Colors.TEXT_MUTED);
        deadlineHelp.setFont(Ui.Metrics.FONT_BASE);
        deadlinePanel.add(deadlineHelp, BorderLayout.SOUTH);

        // combine sections
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(maintenancePanel);
        center.add(Box.createVerticalStrut(16));
        center.add(deadlinePanel);
        inner.add(center, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh All");
        Ui.styleSecondaryButton(refreshBtn);
        refreshBtn.setMnemonic('R');
        refreshBtn.setToolTipText("Reload all settings from database (Alt+R)");
        refreshBtn.addActionListener(e -> {
            updateMaintenanceCheckbox();
            updateDropDeadlineField();
        });

        JPanel actions = createActionBar();
        actions.add(refreshBtn);
        inner.add(actions, BorderLayout.SOUTH);

        // load initial values
        updateMaintenanceCheckbox();
        updateDropDeadlineField();

        return wrapInCard(inner);
    }

    private JLabel createHeadingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Ui.Metrics.FONT_SUBHEADING);
        label.setForeground(Ui.Colors.TEXT_HEADING);
        return label;
    }

    private JPanel createActionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        return panel;
    }

    private JScrollPane createScrollPane(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(Ui.Colors.CARD);
        return pane;
    }

    private void attachSearchFilter(JTextField field, TableRowSorter<DefaultTableModel> sorter) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String text = field.getText();
                if (text == null || text.isBlank()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text.trim())));
                }
            }
        });
    }

    private void showAddUserDialog() {
        JDialog dialog = createDialog("Add User", 520, 420);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BorderLayout(12, 12));

        JLabel heading = createHeadingLabel("Create new user");
        JLabel subtitle = new JLabel("Provide login details and profile information.");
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
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});
        JTextField rollField = new JTextField();
        JTextField programTextField = new JTextField();
        JComboBox<String> programCombo = new JComboBox<>(STUDENT_PROGRAMS);
        JPanel programSwitcher = new JPanel(new CardLayout());
        programSwitcher.setOpaque(false);
        programSwitcher.add(programCombo, "STUDENT");
        programSwitcher.add(programTextField, "OTHER");
        ((CardLayout) programSwitcher.getLayout()).show(programSwitcher, "STUDENT");

        Ui.styleTextField(usernameField);
        Ui.styleTextField(passwordField);
        Ui.styleTextField(rollField);
        Ui.styleTextField(programTextField);
        Ui.styleFilterPill(roleCombo);
        Ui.styleFilterPill(programCombo);

        int minYear = minimumAcademicYear();
        int maxYear = maximumAcademicYear();
        int initialYear = DEFAULT_YEAR;
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(initialYear, minYear, maxYear, 1));
        configureYearSpinner(yearSpinner, 140);

        addFormRow(form, gbc, 0, "Username", usernameField);
        addFormRow(form, gbc, 1, "Password", passwordField);
        addFormRow(form, gbc, 2, "Role", roleCombo);
        JLabel rollLabel = addFormRow(form, gbc, 3, "Roll Number", rollField);
        JLabel programLabel = addFormRow(form, gbc, 4, "Program", programSwitcher);
        JLabel yearLabel = addFormRow(form, gbc, 5, "Year", yearSpinner);

        roleCombo.addActionListener(e -> {
            UserRole selectedRole = UserRole.valueOf((String) roleCombo.getSelectedItem());
            boolean isStudent = selectedRole == UserRole.STUDENT;
            ((CardLayout) programSwitcher.getLayout()).show(programSwitcher, isStudent ? "STUDENT" : "OTHER");
            rollLabel.setText(isStudent ? "Roll Number" : "Department");
            programLabel.setText(isStudent ? "Program" : "Extra Info");
            // show/hide year field
            yearLabel.setVisible(isStudent);
            yearSpinner.setVisible(isStudent);
        });

        JButton cancelBtn = new JButton("Cancel");
        Ui.styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton createBtn = new JButton("Create");
        Ui.stylePrimaryButton(createBtn);
        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            UserRole role = UserRole.valueOf((String) roleCombo.getSelectedItem());
            String identifier = rollField.getText().trim();
            String program = role == UserRole.STUDENT
                ? (String) programCombo.getSelectedItem()
                : programTextField.getText().trim();
            // year only for students
            int year = role == UserRole.STUDENT ? (Integer) yearSpinner.getValue() : 0;

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username and password are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            var result = AdminService.createUser(username, password, role, identifier, program, year);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshUsers();
            } else {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel footer = createActionBar();
        footer.add(cancelBtn);
        footer.add(createBtn);

        card.add(header, BorderLayout.NORTH);
        // wrap in scroll pane
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(Ui.Colors.CARD);
        formScroll.setPreferredSize(new Dimension(500, 300));
        card.add(formScroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        dialog.add(card, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditUserDialog() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a user to edit.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // get model row
        int modelRow = usersTable.convertRowIndexToModel(selectedRow);
        int userId = (Integer) usersModel.getValueAt(modelRow, 0);
        String currentUsername = (String) usersModel.getValueAt(modelRow, 1);
        String roleStr = (String) usersModel.getValueAt(modelRow, 2);
        UserRole currentRole = UserRole.valueOf(roleStr);

        // get current user
        try {
            var userInfo = edu.univ.erp.data.AuthDAO.getUserInfo(userId);
            if (userInfo == null) {
                JOptionPane.showMessageDialog(this, "User not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // get profile info
            String rollNo = "";
            String program = "";
            int year = DEFAULT_YEAR;
            String department = "";

            if (currentRole == UserRole.STUDENT) {
                var student = ErpDAO.getStudent(userId);
                if (student != null) {
                    rollNo = student.getRollNo();
                    program = student.getProgram();
                    year = student.getYear();
                }
            } else if (currentRole == UserRole.INSTRUCTOR) {
                var instructor = ErpDAO.getInstructor(userId);
                if (instructor != null) {
                    department = instructor.getDepartment();
                }
            }

            JDialog dialog = createDialog("Edit User", 520, 420);

            JPanel card = Ui.createContentCard();
            card.setLayout(new BorderLayout(12, 12));

            JLabel heading = createHeadingLabel("Edit user");
            JLabel subtitle = new JLabel("Update user information and profile details.");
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
            gbc.insets = new Insets(6, 6, 6, 6);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JTextField usernameField = new JTextField(currentUsername);
            JComboBox<String> roleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});
            roleCombo.setSelectedItem(roleStr);
            JTextField rollField = new JTextField(rollNo);
            JTextField programTextField = new JTextField(department);
            JComboBox<String> programCombo = new JComboBox<>(STUDENT_PROGRAMS);
            if (currentRole == UserRole.STUDENT && !program.isEmpty()) {
                programCombo.setSelectedItem(program);
            }
            JPanel programSwitcher = new JPanel(new CardLayout());
            programSwitcher.setOpaque(false);
            programSwitcher.add(programCombo, "STUDENT");
            programSwitcher.add(programTextField, "OTHER");
            ((CardLayout) programSwitcher.getLayout()).show(programSwitcher, 
                currentRole == UserRole.STUDENT ? "STUDENT" : "OTHER");

            Ui.styleTextField(usernameField);
            Ui.styleTextField(rollField);
            Ui.styleTextField(programTextField);
            Ui.styleFilterPill(roleCombo);
            Ui.styleFilterPill(programCombo);

            int minYear = minimumAcademicYear();
            int maxYear = maximumAcademicYear();
            int initialYear = Math.max(minYear, Math.min(maxYear, year));
            JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(initialYear, minYear, maxYear, 1));
            configureYearSpinner(yearSpinner, 140);

            addFormRow(form, gbc, 0, "Username", usernameField);
            addFormRow(form, gbc, 1, "Role", roleCombo);
            JLabel rollLabel = addFormRow(form, gbc, 2, "Roll Number", rollField);
            JLabel programLabel = addFormRow(form, gbc, 3, "Program", programSwitcher);
            JLabel yearLabel = addFormRow(form, gbc, 4, "Year", yearSpinner);

            // set visibility
            boolean isStudent = currentRole == UserRole.STUDENT;
            rollLabel.setText(isStudent ? "Roll Number" : "Department");
            programLabel.setText(isStudent ? "Program" : "Department");
            yearLabel.setVisible(isStudent);
            yearSpinner.setVisible(isStudent);

            roleCombo.addActionListener(e -> {
                UserRole selectedRole = UserRole.valueOf((String) roleCombo.getSelectedItem());
                boolean isStudentNow = selectedRole == UserRole.STUDENT;
                ((CardLayout) programSwitcher.getLayout()).show(programSwitcher, isStudentNow ? "STUDENT" : "OTHER");
                rollLabel.setText(isStudentNow ? "Roll Number" : "Department");
                programLabel.setText(isStudentNow ? "Program" : "Department");
                yearLabel.setVisible(isStudentNow);
                yearSpinner.setVisible(isStudentNow);
            });

            JButton cancelBtn = new JButton("Cancel");
            Ui.styleSecondaryButton(cancelBtn);
            cancelBtn.addActionListener(e -> dialog.dispose());

            JButton updateBtn = new JButton("Update");
            Ui.stylePrimaryButton(updateBtn);
            updateBtn.addActionListener(e -> {
                String username = usernameField.getText().trim();
                UserRole role = UserRole.valueOf((String) roleCombo.getSelectedItem());
                String identifier = rollField.getText().trim();
                String programOrDept = role == UserRole.STUDENT
                    ? (String) programCombo.getSelectedItem()
                    : programTextField.getText().trim();
                int yearValue = role == UserRole.STUDENT ? (Integer) yearSpinner.getValue() : 0;

                if (username.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Username is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                var result = AdminService.updateUser(userId, username, role, identifier, programOrDept, yearValue);
                if (result.isSuccess()) {
                    JOptionPane.showMessageDialog(dialog, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshUsers();
                } else {
                    JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JPanel footer = createActionBar();
            footer.add(cancelBtn);
            footer.add(updateBtn);

            card.add(header, BorderLayout.NORTH);
            JScrollPane formScroll = new JScrollPane(form);
            formScroll.setBorder(BorderFactory.createEmptyBorder());
            formScroll.getViewport().setBackground(Ui.Colors.CARD);
            formScroll.setPreferredSize(new Dimension(500, 300));
            card.add(formScroll, BorderLayout.CENTER);
            card.add(footer, BorderLayout.SOUTH);

            dialog.add(card, BorderLayout.CENTER);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading user data: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a user to delete.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // get model row
        int modelRow = usersTable.convertRowIndexToModel(selectedRow);
        int userId = (Integer) usersModel.getValueAt(modelRow, 0);
        String username = (String) usersModel.getValueAt(modelRow, 1);
        String role = (String) usersModel.getValueAt(modelRow, 2);

        // prevent self-deletion
        int currentUserId = edu.univ.erp.auth.Session.getInstance().getUserId();
        if (userId == currentUserId) {
            JOptionPane.showMessageDialog(this,
                "Cannot delete your own account.",
                "Invalid Operation", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // confirmation dialog
        String message;
        int messageType;
        if ("ADMIN".equals(role)) {
            message = String.format(
                "Warning: You are about to delete an ADMIN user:\n\n" +
                "Username: %s\n" +
                "User ID: %d\n\n" +
                "This action cannot be undone. All related data (enrollments, grades, etc.) will be deleted.\n\n" +
                "Are you sure you want to proceed?",
                username, userId);
            messageType = JOptionPane.WARNING_MESSAGE;
        } else {
            message = String.format(
                "Are you sure you want to delete this user?\n\n" +
                "Username: %s\n" +
                "Role: %s\n" +
                "User ID: %d\n\n" +
                "This action cannot be undone. All related data (enrollments, grades, etc.) will be deleted.",
                username, role, userId);
            messageType = JOptionPane.QUESTION_MESSAGE;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            message,
            "Confirm Delete User",
            JOptionPane.YES_NO_OPTION,
            messageType);

        if (confirm == JOptionPane.YES_OPTION) {
            var result = AdminService.deleteUser(userId);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                    result.getMessage(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshUsers();
            } else {
                JOptionPane.showMessageDialog(this,
                    result.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddCourseDialog() {
        JDialog dialog = createDialog("Add Course", 580, 600);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BorderLayout(12, 12));

        JLabel heading = createHeadingLabel("Create new course");
        JLabel subtitle = new JLabel("Specify course details, allowed branches, and assessment components.");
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
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        Ui.styleTextField(codeField);
        Ui.styleTextField(titleField);

        JSpinner creditsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        creditsSpinner.setPreferredSize(new Dimension(120, 32));
        Ui.styleSpinner(creditsSpinner);

        Map<String, JCheckBox> branchCheckboxes = new LinkedHashMap<>();
        JPanel branchPanel = new JPanel(new GridLayout(0, 4, 8, 8));
        branchPanel.setOpaque(false);
        for (String branch : STUDENT_PROGRAMS) {
            JCheckBox box = new JCheckBox(branch, true);
            box.setOpaque(false);
            branchCheckboxes.put(branch, box);
            branchPanel.add(box);
        }

        // course components
        JPanel componentsPanel = new JPanel();
        componentsPanel.setLayout(new BoxLayout(componentsPanel, BoxLayout.Y_AXIS));
        componentsPanel.setOpaque(false);
        componentsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Ui.Colors.BORDER_SOFT, 1),
            "Assessment Components (percentages must sum to 100%)"
        ));
        
        List<JPanel> componentRows = new ArrayList<>();
        JLabel totalLabel = new JLabel("Total: 0%");
        totalLabel.setForeground(Ui.Colors.TEXT_MUTED);
        totalLabel.setFont(Ui.Metrics.FONT_BASE);
        
        Runnable updateTotal = () -> {
            double total = 0;
            for (JPanel row : componentRows) {
                JSpinner spinner = (JSpinner) row.getComponent(1);
                total += (Double) spinner.getValue();
            }
            totalLabel.setText("Total: " + String.format("%.2f", total) + "%");
            totalLabel.setForeground(Math.abs(total - 100.0) < 0.01 ? 
                Ui.Colors.TEXT_BODY : new Color(200, 0, 0));
        };
        
        JButton addComponentBtn = new JButton("+ Add Component");
        Ui.styleSecondaryButton(addComponentBtn);
        addComponentBtn.addActionListener(e -> {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row.setOpaque(false);
            
            JTextField nameField = new JTextField(15);
            Ui.styleTextField(nameField);
            nameField.setToolTipText("Enter component name (e.g., Quiz, Midterm, Final)");
            
            JSpinner percentSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 1.0));
            percentSpinner.setPreferredSize(new Dimension(80, 32));
            Ui.styleSpinner(percentSpinner);
            percentSpinner.addChangeListener(ev -> updateTotal.run());
            
            JButton removeBtn = new JButton("Remove");
            Ui.styleSecondaryButton(removeBtn);
            removeBtn.addActionListener(ev -> {
                componentsPanel.remove(row);
                componentRows.remove(row);
                componentsPanel.remove(totalLabel);
                componentsPanel.add(totalLabel);
                updateTotal.run();
                dialog.pack();
            });
            
            row.add(new JLabel("Name:"));
            row.add(nameField);
            row.add(new JLabel("%:"));
            row.add(percentSpinner);
            row.add(removeBtn);
            
            componentsPanel.remove(totalLabel);
            componentsPanel.add(row);
            componentsPanel.add(totalLabel);
            componentRows.add(row);
            dialog.pack();
        });
        
        JPanel componentsHeader = new JPanel(new BorderLayout());
        componentsHeader.setOpaque(false);
        componentsHeader.add(new JLabel("Assessment Components"), BorderLayout.WEST);
        componentsHeader.add(addComponentBtn, BorderLayout.EAST);
        
        JPanel componentsContainer = new JPanel(new BorderLayout(8, 8));
        componentsContainer.setOpaque(false);
        componentsContainer.add(componentsHeader, BorderLayout.NORTH);
        
        JScrollPane componentsScroll = new JScrollPane(componentsPanel);
        componentsScroll.setBorder(BorderFactory.createEmptyBorder());
        componentsScroll.setPreferredSize(new Dimension(500, 150));
        componentsScroll.getViewport().setBackground(Ui.Colors.CARD);
        componentsContainer.add(componentsScroll, BorderLayout.CENTER);
        componentsContainer.add(totalLabel, BorderLayout.SOUTH);

        addFormRow(form, gbc, 0, "Course Code", codeField);
        addFormRow(form, gbc, 1, "Title", titleField);
        addFormRow(form, gbc, 2, "Credits", creditsSpinner);
        addFormRow(form, gbc, 3, "Allowed Branches", branchPanel);
        addFormRow(form, gbc, 4, "", componentsContainer);

        JButton cancelBtn = new JButton("Cancel");
        Ui.styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton createBtn = new JButton("Create");
        Ui.stylePrimaryButton(createBtn);
        createBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            int credits = (Integer) creditsSpinner.getValue();
            List<String> allowedBranches = branchCheckboxes.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
            if (allowedBranches.isEmpty() || allowedBranches.size() == branchCheckboxes.size()) {
                allowedBranches = Collections.emptyList();
            }
            
            // collect components
            Map<String, Double> components = new LinkedHashMap<>();
            for (JPanel row : componentRows) {
                JTextField nameField = (JTextField) row.getComponent(1);
                JSpinner percentSpinner = (JSpinner) row.getComponent(3);
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    components.put(name, (Double) percentSpinner.getValue());
                }
            }

            var result = AdminService.createCourse(code, title, credits, allowedBranches, 
                components.isEmpty() ? null : components);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshCourses();
            } else {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel footer = createActionBar();
        footer.add(cancelBtn);
        footer.add(createBtn);

        card.add(header, BorderLayout.NORTH);
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(Ui.Colors.CARD);
        card.add(formScroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        dialog.add(card, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void deleteSelectedCourse() {
        int viewRow = coursesTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = coursesTable.convertRowIndexToModel(viewRow);
        String code = (String) coursesModel.getValueAt(modelRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete course " + code + "? Sections linked to this course will also be removed.",
            "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        var result = AdminService.deleteCourse(code);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshCourses();
            refreshSections();
        } else {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddSectionDialog() {
        JDialog dialog = createDialog("Add Section", 560, 480);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BorderLayout(12, 12));

        JLabel heading = createHeadingLabel("Create new section");
        JLabel subtitle = new JLabel("Associate a course with schedule, room, and capacity.");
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

        // course dropdown (must be first)
        JComboBox<String> courseCodeCombo = new JComboBox<>();
        courseCodeCombo.setEditable(false);
        courseCodeCombo.addItem("-- Select Course --");
        try {
            var courses = AdminService.getAllCourses();
            if (courses.isEmpty()) {
                courseCodeCombo.addItem("No courses available - create a course first");
            } else {
                for (var course : courses) {
                    courseCodeCombo.addItem(course.getCode() + " - " + course.getTitle());
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, 
                "Error loading courses: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        Ui.styleFilterPill(courseCodeCombo);
        courseCodeCombo.setPreferredSize(new Dimension(350, 32));
        
        // days selection
        JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        daysPanel.setOpaque(false);
        JCheckBox monCheck = new JCheckBox("Mon");
        JCheckBox tueCheck = new JCheckBox("Tue");
        JCheckBox wedCheck = new JCheckBox("Wed");
        JCheckBox thuCheck = new JCheckBox("Thu");
        JCheckBox friCheck = new JCheckBox("Fri");
        monCheck.setOpaque(false);
        tueCheck.setOpaque(false);
        wedCheck.setOpaque(false);
        thuCheck.setOpaque(false);
        friCheck.setOpaque(false);
        monCheck.setFont(Ui.Metrics.FONT_BASE);
        tueCheck.setFont(Ui.Metrics.FONT_BASE);
        wedCheck.setFont(Ui.Metrics.FONT_BASE);
        thuCheck.setFont(Ui.Metrics.FONT_BASE);
        friCheck.setFont(Ui.Metrics.FONT_BASE);
        daysPanel.add(monCheck);
        daysPanel.add(tueCheck);
        daysPanel.add(wedCheck);
        daysPanel.add(thuCheck);
        daysPanel.add(friCheck);
        
        // time selection
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        timePanel.setOpaque(false);
        
        // start time
        JSpinner startHourSpinner = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
        JSpinner startMinSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 15));
        Ui.styleSpinner(startHourSpinner);
        Ui.styleSpinner(startMinSpinner);
        startHourSpinner.setPreferredSize(new Dimension(60, 32));
        startMinSpinner.setPreferredSize(new Dimension(60, 32));
        
        JLabel timeSeparator1 = new JLabel(":");
        timeSeparator1.setFont(Ui.Metrics.FONT_BASE);
        timeSeparator1.setForeground(Ui.Colors.TEXT_BODY);
        
        JLabel timeToLabel = new JLabel("to");
        timeToLabel.setFont(Ui.Metrics.FONT_BASE);
        timeToLabel.setForeground(Ui.Colors.TEXT_BODY);
        timeToLabel.setPreferredSize(new Dimension(30, 32));
        
        // end time
        JSpinner endHourSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 23, 1));
        JSpinner endMinSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 59, 15));
        Ui.styleSpinner(endHourSpinner);
        Ui.styleSpinner(endMinSpinner);
        endHourSpinner.setPreferredSize(new Dimension(60, 32));
        endMinSpinner.setPreferredSize(new Dimension(60, 32));
        
        JLabel timeSeparator2 = new JLabel(":");
        timeSeparator2.setFont(Ui.Metrics.FONT_BASE);
        timeSeparator2.setForeground(Ui.Colors.TEXT_BODY);
        
        timePanel.add(new JLabel("Start:"));
        timePanel.add(startHourSpinner);
        timePanel.add(timeSeparator1);
        timePanel.add(startMinSpinner);
        timePanel.add(Box.createHorizontalStrut(12));
        timePanel.add(timeToLabel);
        timePanel.add(Box.createHorizontalStrut(12));
        timePanel.add(new JLabel("End:"));
        timePanel.add(endHourSpinner);
        timePanel.add(timeSeparator2);
        timePanel.add(endMinSpinner);
        
        JTextField roomField = new JTextField();
        Ui.styleTextField(roomField);

        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 200, 1));
        Ui.styleSpinner(capacitySpinner);

        JComboBox<SemesterOption> semesterPicker = new JComboBox<>(SEMESTER_OPTIONS);
        semesterPicker.setSelectedItem(optionForValue(defaultSemesterOption().value()));
        Ui.styleFilterPill(semesterPicker);
        semesterPicker.setPreferredSize(new Dimension(150, 32));

        int minYear = minimumAcademicYear();
        int maxYear = maximumAcademicYear();
        JSpinner yearPicker = new JSpinner(new SpinnerNumberModel(DEFAULT_YEAR, minYear, maxYear, 1));
        configureYearSpinner(yearPicker, 140);

        addFormRow(form, gbc, 0, "Course", courseCodeCombo);
        addFormRow(form, gbc, 1, "Days", daysPanel);
        addFormRow(form, gbc, 2, "Time", timePanel);
        addFormRow(form, gbc, 3, "Room", roomField);
        addFormRow(form, gbc, 4, "Capacity", capacitySpinner);
        addFormRow(form, gbc, 5, "Semester", semesterPicker);
        addFormRow(form, gbc, 6, "Year", yearPicker);

        JButton cancelBtn = new JButton("Cancel");
        Ui.styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton createBtn = new JButton("Create");
        Ui.stylePrimaryButton(createBtn);
        createBtn.addActionListener(e -> {
            Object selected = courseCodeCombo.getSelectedItem();
            if (selected == null || selected.toString().equals("-- Select Course --")) {
                JOptionPane.showMessageDialog(dialog, "Please select a course.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // extract course code
            String selectedText = selected.toString();
            String courseCode = selectedText.contains(" - ") 
                ? selectedText.substring(0, selectedText.indexOf(" - ")).trim()
                : selectedText.trim();
            
            // build days string
            List<String> selectedDays = new ArrayList<>();
            if (monCheck.isSelected()) selectedDays.add("Mon");
            if (tueCheck.isSelected()) selectedDays.add("Tue");
            if (wedCheck.isSelected()) selectedDays.add("Wed");
            if (thuCheck.isSelected()) selectedDays.add("Thu");
            if (friCheck.isSelected()) selectedDays.add("Fri");
            
            if (selectedDays.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select at least one day.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // build time string
            int startHour = (Integer) startHourSpinner.getValue();
            int startMin = (Integer) startMinSpinner.getValue();
            int endHour = (Integer) endHourSpinner.getValue();
            int endMin = (Integer) endMinSpinner.getValue();
            
            // validate time
            if (endHour < startHour || (endHour == startHour && endMin <= startMin)) {
                JOptionPane.showMessageDialog(dialog, "End time must be after start time.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String startTime = String.format("%02d:%02d", startHour, startMin);
            String endTime = String.format("%02d:%02d", endHour, endMin);
            String daysStr = String.join(" ", selectedDays);
            String dayTime = daysStr + " " + startTime + "-" + endTime;
            
            String room = roomField.getText().trim();
            int capacity = (Integer) capacitySpinner.getValue();
            SemesterOption option = (SemesterOption) semesterPicker.getSelectedItem();
            String semester = option != null ? option.value() : defaultSemesterOption().value();
            int year = (Integer) yearPicker.getValue();
            
            if (room.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Room is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            var result = AdminService.createSection(courseCode, null, dayTime, room, capacity, semester, year);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshSections();
            } else {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel footer = createActionBar();
        footer.add(cancelBtn);
        footer.add(createBtn);

        card.add(header, BorderLayout.NORTH);
        // wrap in scroll pane, especially the Course field
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(Ui.Colors.CARD);
        formScroll.setPreferredSize(new Dimension(500, 300));
        card.add(formScroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        dialog.add(card, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showAssignInstructorDialog() {
        int viewRow = sectionsTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = sectionsTable.convertRowIndexToModel(viewRow);
        int sectionId = (Integer) sectionsModel.getValueAt(modelRow, 0);
        String courseCode = (String) sectionsModel.getValueAt(modelRow, 1);

        // Create a proper dialog with instructor dropdown
        JDialog dialog = createDialog("Assign Instructor", 450, 200);

        JPanel card = Ui.createContentCard();
        card.setLayout(new BorderLayout(12, 12));

        JLabel heading = createHeadingLabel("Assign instructor to section");
        JLabel subtitle = new JLabel("Section ID: " + sectionId + " | Course: " + courseCode);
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

        JComboBox<String> instructorCombo = new JComboBox<>();
        instructorCombo.addItem("-- Unassign (No Instructor) --");
        
        try {
            var instructors = ErpDAO.getAllInstructorsWithUsernames();
            if (instructors.isEmpty()) {
                instructorCombo.addItem("No instructors available");
            } else {
                for (Object[] instr : instructors) {
                    int userId = (Integer) instr[0];
                    String username = (String) instr[1];
                    String department = (String) instr[2];
                    instructorCombo.addItem(userId + " - " + username + " (" + department + ")");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog,
                "Error loading instructors: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            dialog.dispose();
            return;
        }
        
        Ui.styleFilterPill(instructorCombo);
        instructorCombo.setPreferredSize(new Dimension(350, 32));

        addFormRow(form, gbc, 0, "Instructor", instructorCombo);

        JButton cancelBtn = new JButton("Cancel");
        Ui.styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton assignBtn = new JButton("Assign");
        Ui.stylePrimaryButton(assignBtn);
        assignBtn.addActionListener(e -> {
            Object selected = instructorCombo.getSelectedItem();
            if (selected == null || selected.toString().equals("-- Unassign (No Instructor) --")) {
                // Unassign instructor (set to null)
                try {
                    ErpDAO.assignInstructorToSection(sectionId, null);
                    JOptionPane.showMessageDialog(dialog, "Instructor unassigned successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshSections();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }
            
            if (selected.toString().equals("No instructors available")) {
                JOptionPane.showMessageDialog(dialog, "No instructors available to assign.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Extract user ID from "ID - username (department)" format
            String selectedText = selected.toString();
            try {
                int instructorId = Integer.parseInt(selectedText.substring(0, selectedText.indexOf(" - ")).trim());
                var result = AdminService.assignInstructor(sectionId, instructorId);
                if (result.isSuccess()) {
                    JOptionPane.showMessageDialog(dialog, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshSections();
                } else {
                    JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error parsing instructor ID: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel footer = createActionBar();
        footer.add(cancelBtn);
        footer.add(assignBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        dialog.add(card, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void toggleMaintenanceMode() {
        boolean enabled = maintenanceCheckbox.isSelected();
        var result = AdminService.toggleMaintenanceMode(enabled);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
            updateMaintenanceBanner();
        } else {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            updateMaintenanceCheckbox();
        }
    }

    private void updateMaintenanceCheckbox() {
        try {
            boolean enabled = ErpDAO.isMaintenanceMode();
            maintenanceCheckbox.setSelected(enabled);
        } catch (Exception ignored) {
        }
    }

    private void setDropDeadline() {
        String deadline = dropDeadlineField.getText().trim();
        if (deadline.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a deadline date.", "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        var result = AdminService.setDropDeadline(deadline);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
            updateDropDeadlineField();
        } else {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDropDeadlineField() {
        String deadline = AdminService.getDropDeadline();
        if (deadline != null) {
            dropDeadlineField.setText(deadline);
        } else {
            dropDeadlineField.setText("");
        }
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        try {
            var users = edu.univ.erp.data.AuthDAO.getAllUsers();
            for (var user : users) {
                String status = "Active";
                try {
                    boolean isLocked = edu.univ.erp.data.AuthDAO.isUserLocked(user.getUserId());
                    if (isLocked) {
                        status = "🔒 Locked";
                    } else if (!"ACTIVE".equals(user.getStatus())) {
                        status = user.getStatus();
                    }
                } catch (Exception e) {
                    // If we can't check lock status, just use the status from user info
                    if (!"ACTIVE".equals(user.getStatus())) {
                        status = user.getStatus();
                    }
                }
                
                usersModel.addRow(new Object[]{
                    user.getUserId(),
                    user.getUsername(),
                    user.getRole().name(),
                    status
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading users: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void unlockSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a user to unlock.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // get model row
        int modelRow = usersTable.convertRowIndexToModel(selectedRow);
        int userId = (Integer) usersModel.getValueAt(modelRow, 0);
        String username = (String) usersModel.getValueAt(modelRow, 1);
        String status = (String) usersModel.getValueAt(modelRow, 3);

        // Check if user is actually locked
        if (!status.contains("Locked")) {
            JOptionPane.showMessageDialog(this,
                "This user account is not locked.",
                "Not Locked", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Unlock account for user '%s' (ID: %d)?", username, userId),
            "Confirm Unlock",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            var result = AdminService.unlockUser(userId);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                    result.getMessage(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshUsers();
            } else {
                JOptionPane.showMessageDialog(this,
                    result.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshCourses() {
        coursesModel.setRowCount(0);
        var courses = AdminService.getAllCourses();
        for (Course course : courses) {
            coursesModel.addRow(new Object[]{
                course.getCode(),
                course.getTitle(),
                course.getCredits(),
                course.allowedBranchesAsString()
            });
        }
    }

    private void refreshSections() {
        sectionsModel.setRowCount(0);
        var sections = AdminService.getAllSections(currentSemester, currentYear);
        for (var section : sections) {
            sectionsModel.addRow(new Object[]{
                section.getSectionId(),
                section.getCourseCode(),
                section.getInstructorName() != null ? section.getInstructorName() : "Unassigned",
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity(),
                section.getAvailableSeats()
            });
        }
    }

    private JDialog createDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Ui.Colors.BACKGROUND);
        return dialog;
    }

    private JLabel addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setForeground(Ui.Colors.TEXT_HEADING);
        label.setFont(Ui.Metrics.FONT_BASE);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        return label;
    }
}


