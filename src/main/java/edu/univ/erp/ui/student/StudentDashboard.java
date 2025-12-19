package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.service.ServiceResult;
import edu.univ.erp.ui.BaseDashboard;
import edu.univ.erp.ui.common.Ui;
import edu.univ.erp.util.ExportUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Student dashboard with catalogue, registrations, timetable, and grades.
 */
public class StudentDashboard extends BaseDashboard {
    private final Session session = Session.getInstance();

    private JTabbedPane tabbedPane;
    private JTable catalogTable;
    private JTable enrollmentsTable;
    private JTable gradesTable;
    private DefaultTableModel catalogModel;
    private DefaultTableModel enrollmentModel;
    private DefaultTableModel gradesModel;
    private TableRowSorter<DefaultTableModel> catalogSorter;
    private TableRowSorter<DefaultTableModel> enrollmentSorter;
    private TableRowSorter<DefaultTableModel> gradesSorter;
    private JPanel timetablePanel;
    private JComboBox<SemesterOption> semesterCombo;
    private JSpinner yearSpinner;
    private JComboBox<String> courseFilterCombo;
    private List<ErpDAO.GradeInfo> allGrades;
    private JPanel finalGradesPanel;

    private String currentSemester = defaultSemesterOption().value();
    private int currentYear = initialAcademicYear();

    public StudentDashboard() {
        super("Student Dashboard");
        setVisible(true);
    }

    @Override
    protected void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Ui.Metrics.FONT_SUBHEADING);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder());

        tabbedPane.addTab("Catalogue", buildCatalogueTab());
        tabbedPane.addTab("My Registrations", buildRegistrationsTab());
        tabbedPane.addTab("Timetable", buildTimetableTab());
        tabbedPane.addTab("Grades", buildGradesTab());

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        container.add(buildFiltersBar(), BorderLayout.NORTH);
        container.add(tabbedPane, BorderLayout.CENTER);

        layoutMaintenanceBanner(container);

        SwingUtilities.invokeLater(this::refreshAll);
    }

    private JComponent buildCatalogueTab() {
        catalogModel = new DefaultTableModel(new Object[]{
            "Section ID", "Course", "Credits", "Instructor", "Schedule", "Room", "Capacity", "Available", "Allowed Branches"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        catalogTable = new JTable(catalogModel);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.beautifyTable(catalogTable);
        catalogSorter = new TableRowSorter<>(catalogModel);
        catalogTable.setRowSorter(catalogSorter);
        alignNumericColumns(catalogTable, List.of(2, 6, 7));

        JTextField searchField = Ui.createSearchField("Search sections");
        attachSearchFilter(searchField, catalogSorter);

        JLabel heading = headingLabel("Section catalogue");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(searchField, BorderLayout.CENTER);

        JButton registerBtn = new JButton("Register");
        Ui.stylePrimaryButton(registerBtn);
        registerBtn.setMnemonic('R');
        registerBtn.setToolTipText("Enroll in the selected section (Alt+R)");
        registerBtn.addActionListener(e -> registerSelectedSection());
        registerMaintenanceAwareButton(registerBtn);

        JPanel actions = actionBar();
        actions.add(registerBtn);

        JScrollPane scrollPane = scrollPane(catalogTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JPanel buildFiltersBar() {
        JPanel filterBar = new JPanel(new BorderLayout(12, 8));
        filterBar.setOpaque(false);

        JLabel subtitle = new JLabel("Current term");
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setFont(Ui.Metrics.FONT_BASE);
        filterBar.add(subtitle, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);

        semesterCombo = new JComboBox<>(SEMESTER_OPTIONS);
        semesterCombo.setSelectedItem(optionForValue(currentSemester));
        semesterCombo.addActionListener(e -> {
            SemesterOption option = (SemesterOption) semesterCombo.getSelectedItem();
            if (option != null) {
                currentSemester = option.value();
                refreshAll();
            }
        });
        Ui.styleFilterPill(semesterCombo);
        semesterCombo.setPreferredSize(new Dimension(150, 32));
        semesterCombo.setToolTipText("Semester filter");
        filters.add(semesterCombo);

        int minYear = minimumAcademicYear();
        int maxYear = maximumAcademicYear();
        int initialYear = Math.max(minYear, Math.min(maxYear, currentYear));
        yearSpinner = new JSpinner(new SpinnerNumberModel(initialYear, minYear, maxYear, 1));
        configureYearSpinner(yearSpinner, 120);
        yearSpinner.addChangeListener(e -> {
            currentYear = (Integer) yearSpinner.getValue();
            refreshAll();
        });
        yearSpinner.setToolTipText("Academic year filter");
        filters.add(yearSpinner);

        filterBar.add(filters, BorderLayout.EAST);
        return filterBar;
    }

    private JComponent buildRegistrationsTab() {
        enrollmentModel = new DefaultTableModel(new Object[]{
            "Section ID", "Course", "Schedule", "Room", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        enrollmentsTable = new JTable(enrollmentModel);
        enrollmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.beautifyTable(enrollmentsTable);
        enrollmentSorter = new TableRowSorter<>(enrollmentModel);
        enrollmentsTable.setRowSorter(enrollmentSorter);

        JTextField searchField = Ui.createSearchField("Search registrations");
        attachSearchFilter(searchField, enrollmentSorter);

        JLabel heading = headingLabel("My registrations");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(searchField, BorderLayout.CENTER);

        JButton dropBtn = new JButton("Drop");
        Ui.styleDangerButton(dropBtn);
        dropBtn.setMnemonic('D');
        dropBtn.setToolTipText("Drop the selected section (Alt+D)");
        dropBtn.addActionListener(e -> dropSelectedSection());
        registerMaintenanceAwareButton(dropBtn);

        JPanel actions = actionBar();
        actions.add(dropBtn);

        JScrollPane scrollPane = scrollPane(enrollmentsTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JComponent buildTimetableTab() {
        timetablePanel = new JPanel(new GridLayout(1, 5, 12, 0));
        timetablePanel.setOpaque(false);

        JLabel heading = headingLabel("Weekly timetable");
        JLabel subtitle = new JLabel("Classes grouped by weekday");
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setFont(Ui.Metrics.FONT_BASE);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(timetablePanel, BorderLayout.CENTER);

        return wrapInCard(inner);
    }

    private JComponent buildGradesTab() {
        gradesModel = new DefaultTableModel(new Object[]{
            "Course", "Component", "Score", "Semester", "Year"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gradesTable = new JTable(gradesModel);
        Ui.beautifyTable(gradesTable);
        gradesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradesSorter = new TableRowSorter<>(gradesModel);
        gradesTable.setRowSorter(gradesSorter);
        alignNumericColumns(gradesTable, List.of(2, 4));

        JTextField searchField = Ui.createSearchField("Search grades");
        attachSearchFilter(searchField, gradesSorter);

        courseFilterCombo = new JComboBox<>();
        courseFilterCombo.addItem("All Courses");
        courseFilterCombo.setSelectedItem("All Courses");
        Ui.styleFilterPill(courseFilterCombo);
        courseFilterCombo.setPreferredSize(new Dimension(200, 32));
        courseFilterCombo.addActionListener(e -> filterGradesByCourse());

        JLabel heading = headingLabel("Grades overview");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        filters.add(courseFilterCombo);
        filters.add(searchField);
        header.add(filters, BorderLayout.CENTER);

        JButton exportCsvBtn = new JButton("Export CSV");
        Ui.styleSecondaryButton(exportCsvBtn);
        exportCsvBtn.setMnemonic('C');
        exportCsvBtn.setToolTipText("Save transcript as CSV (Alt+C)");
        exportCsvBtn.addActionListener(e -> exportTranscriptCsv());

        JButton exportPdfBtn = new JButton("Export PDF");
        Ui.styleSecondaryButton(exportPdfBtn);
        exportPdfBtn.setMnemonic('P');
        exportPdfBtn.setToolTipText("Save transcript as PDF (Alt+P)");
        exportPdfBtn.addActionListener(e -> exportTranscriptPdf());

        JPanel actions = actionBar();
        actions.add(exportCsvBtn);
        actions.add(exportPdfBtn);

        JScrollPane scrollPane = scrollPane(gradesTable);

        // Final grades panel at the bottom
        finalGradesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        finalGradesPanel.setOpaque(false);
        finalGradesPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.Colors.BORDER_SOFT),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(finalGradesPanel, BorderLayout.CENTER);
        bottomPanel.add(actions, BorderLayout.EAST);
        inner.add(bottomPanel, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JLabel headingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Ui.Metrics.FONT_SUBHEADING);
        label.setForeground(Ui.Colors.TEXT_HEADING);
        return label;
    }

    private JPanel actionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        return panel;
    }

    private JScrollPane scrollPane(JTable table) {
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

    private void refreshAll() {
        refreshCatalogue();
        refreshRegistrations();
        refreshTimetable();
        refreshGrades();
        updateMaintenanceBanner();
    }

    private void refreshCatalogue() {
        catalogModel.setRowCount(0);
        List<ErpDAO.SectionInfo> sections = StudentService.getAvailableSections(currentSemester, currentYear);
        for (ErpDAO.SectionInfo section : sections) {
            catalogModel.addRow(new Object[]{
                section.getSectionId(),
                section.getCourseCode() + " – " + section.getCourseTitle(),
                section.getCredits(),
                section.getInstructorName() != null ? section.getInstructorName() : "Unassigned",
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity(),
                section.getAvailableSeats(),
                section.allowedBranchesLabel()
            });
        }
    }

    private void refreshRegistrations() {
        enrollmentModel.setRowCount(0);
        List<ErpDAO.EnrollmentInfo> enrollments = StudentService.getMyEnrollments(currentSemester, currentYear);
        for (ErpDAO.EnrollmentInfo enrollment : enrollments) {
            enrollmentModel.addRow(new Object[]{
                enrollment.getSectionId(),
                enrollment.getCourseCode() + " – " + enrollment.getCourseTitle(),
                    enrollment.getDayTime(),
                    enrollment.getRoom(),
                    enrollment.getStatus()
                });
        }
    }

    private void refreshTimetable() {
        timetablePanel.removeAll();
        
        // Group enrollments by day - each enrollment can appear on multiple days
        Map<String, List<ErpDAO.EnrollmentInfo>> grouped = new java.util.HashMap<>();
        List<ErpDAO.EnrollmentInfo> enrollments = StudentService.getMyEnrollments(currentSemester, currentYear);
        
        // filter out dropped enrollments from timetable
        for (ErpDAO.EnrollmentInfo info : enrollments) {
            if ("DROPPED".equals(info.getStatus())) {
                continue;
            }
            List<String> days = extractAllDays(info);
            for (String day : days) {
                grouped.computeIfAbsent(day, k -> new ArrayList<>()).add(info);
            }
        }

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        for (String day : days) {
            JPanel dayColumn = new JPanel();
            dayColumn.setOpaque(false);
            dayColumn.setLayout(new BoxLayout(dayColumn, BoxLayout.Y_AXIS));

            JLabel title = new JLabel(day);
            title.setFont(Ui.Metrics.FONT_SUBHEADING);
            title.setForeground(Ui.Colors.TEXT_HEADING);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            dayColumn.add(title);
            dayColumn.add(Box.createVerticalStrut(8));

            List<ErpDAO.EnrollmentInfo> entries = grouped.getOrDefault(day.toUpperCase(), new ArrayList<>());
            if (entries.isEmpty()) {
                JLabel empty = new JLabel("No classes");
                empty.setForeground(Ui.Colors.TEXT_MUTED);
                empty.setFont(Ui.Metrics.FONT_BASE);
                empty.setAlignmentX(Component.LEFT_ALIGNMENT);
                dayColumn.add(empty);
            } else {
                for (ErpDAO.EnrollmentInfo info : entries) {
                    dayColumn.add(timetableCard(info));
                    dayColumn.add(Box.createVerticalStrut(8));
                }
            }

            timetablePanel.add(dayColumn);
        }
        timetablePanel.revalidate();
        timetablePanel.repaint();
    }

    private JComponent timetableCard(ErpDAO.EnrollmentInfo info) {
        JPanel card = Ui.createContentCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(240, 90));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel course = new JLabel(info.getCourseCode());
        course.setFont(Ui.Metrics.FONT_SUBHEADING);
        course.setForeground(Ui.Colors.TEXT_HEADING);
        course.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel schedule = new JLabel(info.getDayTime() + " • " + info.getRoom());
        schedule.setFont(Ui.Metrics.FONT_BASE);
        schedule.setForeground(Ui.Colors.TEXT_BODY);
        schedule.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(course);
        card.add(Box.createVerticalStrut(4));
        card.add(schedule);
        return card;
    }

    private void refreshGrades() {
        allGrades = StudentService.getMyGrades();
        
        // Update course filter dropdown
        courseFilterCombo.removeAllItems();
        courseFilterCombo.addItem("All Courses");
        
        // Get unique courses
        Set<String> uniqueCourses = new LinkedHashSet<>();
        for (ErpDAO.GradeInfo grade : allGrades) {
            String courseKey = grade.getCourseCode() + " – " + grade.getCourseTitle();
            uniqueCourses.add(courseKey);
        }
        for (String course : uniqueCourses) {
            courseFilterCombo.addItem(course);
        }
        
        // Populate table with all grades (one row per component)
        gradesModel.setRowCount(0);
        for (ErpDAO.GradeInfo grade : allGrades) {
            gradesModel.addRow(new Object[]{
                grade.getCourseCode() + " – " + grade.getCourseTitle(),
                grade.getComponent(),
                grade.getScore() != null ? String.format("%.2f", grade.getScore()) : "",
                grade.getSemester(),
                grade.getYear()
            });
        }
        
        // Update final grades panel
        updateFinalGradesPanel();
        
        // Apply course filter if one is selected
        filterGradesByCourse();
    }
    
    private void updateFinalGradesPanel() {
        finalGradesPanel.removeAll();
        
        // Group grades by course (courseCode + semester + year) to get unique final grades
        Map<String, ErpDAO.GradeInfo> courseFinalGrades = new LinkedHashMap<>();
        for (ErpDAO.GradeInfo grade : allGrades) {
            String key = grade.getCourseCode() + "|" + grade.getSemester() + "|" + grade.getYear();
            if (!courseFinalGrades.containsKey(key) && grade.getFinalGrade() != null) {
                courseFinalGrades.put(key, grade);
            }
        }
        
        if (courseFinalGrades.isEmpty()) {
            JLabel noGradesLabel = new JLabel("No final grades available");
            noGradesLabel.setForeground(Ui.Colors.TEXT_MUTED);
            noGradesLabel.setFont(Ui.Metrics.FONT_BASE);
            finalGradesPanel.add(noGradesLabel);
        } else {
            // Apply course filter if one is selected
            String selectedCourse = (String) courseFilterCombo.getSelectedItem();
            boolean filterActive = selectedCourse != null && !"All Courses".equals(selectedCourse);
            
            for (ErpDAO.GradeInfo grade : courseFinalGrades.values()) {
                String courseDisplay = grade.getCourseCode() + " – " + grade.getCourseTitle();
                
                // Skip if course filter is active and this doesn't match
                if (filterActive && !courseDisplay.equals(selectedCourse)) {
                    continue;
                }
                
                JLabel finalGradeLabel = new JLabel(
                    "<html><b>" + courseDisplay + ":</b> " + 
                    String.format("%.2f", grade.getFinalGrade()) + 
                    " (" + grade.getSemester() + " " + grade.getYear() + ")</html>"
                );
                finalGradeLabel.setFont(Ui.Metrics.FONT_BASE);
                finalGradeLabel.setForeground(Ui.Colors.TEXT_HEADING);
                finalGradesPanel.add(finalGradeLabel);
            }
        }
        
        finalGradesPanel.revalidate();
        finalGradesPanel.repaint();
    }
    
    private void filterGradesByCourse() {
        String selected = (String) courseFilterCombo.getSelectedItem();
        if (selected == null || "All Courses".equals(selected)) {
            gradesSorter.setRowFilter(null);
        } else {
            // Filter by course name (column 0)
            gradesSorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(selected), 0));
        }
        // Update final grades panel to reflect the filter
        updateFinalGradesPanel();
    }

    private void registerSelectedSection() {
        int viewRow = catalogTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section to register.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = catalogTable.convertRowIndexToModel(viewRow);
        int sectionId = (Integer) catalogModel.getValueAt(modelRow, 0);
        ServiceResult result = StudentService.registerForSection(sectionId);
        JOptionPane.showMessageDialog(this, result.getMessage(),
            result.isSuccess() ? "Registered" : "Could not register",
            result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            refreshAll();
    }

    private void dropSelectedSection() {
        int viewRow = enrollmentsTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section to drop.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = enrollmentsTable.convertRowIndexToModel(viewRow);
        int sectionId = (Integer) enrollmentModel.getValueAt(modelRow, 0);
        ServiceResult result = StudentService.dropSection(sectionId);
        JOptionPane.showMessageDialog(this, result.getMessage(),
            result.isSuccess() ? "Dropped" : "Could not drop",
            result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        refreshAll();
    }

    private void exportTranscriptCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Transcript (CSV)");
        chooser.setSelectedFile(new File("transcript.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ExportUtil.exportTranscriptCSV(session.getUserId(), chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Transcript exported successfully.", "Export complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to export transcript: " + e.getMessage(), "Export error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTranscriptPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Transcript (PDF)");
        chooser.setSelectedFile(new File("transcript.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ExportUtil.exportTranscriptPDF(session.getUserId(), chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Transcript exported successfully.", "Export complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to export transcript: " + e.getMessage(), "Export error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void alignNumericColumns(JTable table, List<Integer> columns) {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int column : columns) {
            if (column >= 0 && column < table.getColumnCount()) {
                table.getColumnModel().getColumn(column).setCellRenderer(right);
            }
        }
    }

    /**
     * Extract all days from day_time string (e.g., "Mon Wed 10:30-12:30" -> ["MONDAY", "WEDNESDAY"])
     */
    private List<String> extractAllDays(ErpDAO.EnrollmentInfo info) {
        List<String> days = new ArrayList<>();
        if (info.getDayTime() == null || info.getDayTime().trim().isEmpty()) {
            return days;
        }
        
        String raw = info.getDayTime().trim().toUpperCase();
        String[] parts = raw.split("\\s+");
        
        // Parse days until we hit a time pattern (contains ":" or "-")
        for (String part : parts) {
            if (part.contains(":") || part.contains("-")) {
                break; // We've reached the time portion
            }
            
            String dayKey = null;
            switch (part) {
                case "MON":
                case "MONDAY":
                    dayKey = "MONDAY";
                    break;
                case "TUE":
                case "TUESDAY":
                    dayKey = "TUESDAY";
                    break;
                case "WED":
                case "WEDNESDAY":
                    dayKey = "WEDNESDAY";
                    break;
                case "THU":
                case "THURSDAY":
                    dayKey = "THURSDAY";
                    break;
                case "FRI":
                case "FRIDAY":
                    dayKey = "FRIDAY";
                    break;
            }
            
            if (dayKey != null && !days.contains(dayKey)) {
                days.add(dayKey);
            }
        }
        
        return days;
    }
}

