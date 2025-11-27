package edu.univ.erp.ui.instructor;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.service.ServiceResult;
import edu.univ.erp.ui.BaseDashboard;
import edu.univ.erp.ui.common.Ui;
import edu.univ.erp.util.ExportUtil;

import javax.swing.*;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Instructor dashboard for managing sections and gradebook.
 */
public class InstructorDashboard extends BaseDashboard {
    private JTabbedPane tabbedPane;
    private JTable sectionsTable;
    private JTable studentsTable;
    private DefaultTableModel sectionsModel;
    private DefaultTableModel studentsModel;
    private TableRowSorter<DefaultTableModel> sectionsSorter;
    private TableRowSorter<DefaultTableModel> studentsSorter;
    private JComboBox<SemesterOption> semesterCombo;
    private JSpinner yearSpinner;
    private JLabel sectionAverageLabel;
    private JTextField studentsSearchField; // Store reference to search field
    private JComboBox<String> sectionSelectorCombo; // Section selector in gradebook tab

    private String currentSemester = defaultSemesterOption().value();
    private int currentYear = initialAcademicYear();
    private int selectedSectionId = -1;
    private String selectedCourseCode = null;
    private java.util.Map<String, Double> courseComponents = new java.util.LinkedHashMap<>();

    public InstructorDashboard() {
        super("Instructor Dashboard");
        setVisible(true);
    }

    @Override
    protected void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Ui.Metrics.FONT_SUBHEADING);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder());

        tabbedPane.addTab("My Sections", buildSectionsTab());
        tabbedPane.addTab("Gradebook", buildGradebookTab());

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        container.add(buildFiltersBar(), BorderLayout.NORTH);
        container.add(tabbedPane, BorderLayout.CENTER);

        layoutMaintenanceBanner(container);

        SwingUtilities.invokeLater(this::refreshSections);
    }

    private JPanel buildFiltersBar() {
        JPanel filters = new JPanel(new BorderLayout(12, 8));
        filters.setOpaque(false);

        JLabel subtitle = new JLabel("Teaching term");
        subtitle.setForeground(Ui.Colors.TEXT_MUTED);
        subtitle.setFont(Ui.Metrics.FONT_BASE);
        filters.add(subtitle, BorderLayout.WEST);

        JPanel pickerRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pickerRow.setOpaque(false);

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
        pickerRow.add(semesterCombo);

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
        pickerRow.add(yearSpinner);

        filters.add(pickerRow, BorderLayout.EAST);
        return filters;
    }

    private JComponent buildSectionsTab() {
        sectionsModel = new DefaultTableModel(new Object[]{
            "Section ID", "Course", "Schedule", "Room", "Capacity"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sectionsTable = new JTable(sectionsModel);
        sectionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.beautifyTable(sectionsTable);
        sectionsSorter = new TableRowSorter<>(sectionsModel);
        sectionsTable.setRowSorter(sectionsSorter);
        alignNumericColumns(sectionsTable, List.of(4));

        sectionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = sectionsTable.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = sectionsTable.convertRowIndexToModel(viewRow);
                    // Clear old data before loading new section
                    studentsModel.setRowCount(0);
                    courseComponents.clear();
                    
                    selectedSectionId = (Integer) sectionsModel.getValueAt(modelRow, 0);
                    selectedCourseCode = (String) sectionsModel.getValueAt(modelRow, 1);
                    // Update section selector in gradebook tab
                    if (sectionSelectorCombo != null) {
                        sectionSelectorCombo.setSelectedItem(selectedSectionId + " - " + selectedCourseCode);
                    }
                    updateCourseComponents();
                    rebuildStudentsTable();
                    refreshStudents();
                    updateAverageLabel();
                } else {
                    // No selection - clear everything
                    selectedSectionId = -1;
                    selectedCourseCode = null;
                    courseComponents.clear();
                    rebuildStudentsTable();
                    studentsModel.setRowCount(0);
                    sectionAverageLabel.setText("Average: --");
                }
            }
        });

        JTextField searchField = Ui.createSearchField("Search sections");
        attachSearchFilter(searchField, sectionsSorter);

        JLabel heading = headingLabel("Assigned sections");

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(searchField, BorderLayout.CENTER);

        sectionAverageLabel = new JLabel("Average: --");
        sectionAverageLabel.setFont(Ui.Metrics.FONT_BASE);
        sectionAverageLabel.setForeground(Ui.Colors.TEXT_MUTED);
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        stats.setOpaque(false);
        stats.add(sectionAverageLabel);

        JScrollPane scrollPane = scrollPane(sectionsTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(stats, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JComponent buildGradebookTab() {
        // Initialize with default columns - will be rebuilt when section is selected
        studentsModel = new DefaultTableModel(new Object[]{
            "Roll No", "Student ID", "Program", "Final Grade"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // First 3 columns are fixed, then component columns, then final grade
                int fixedCols = 3;
                return column >= fixedCols && column < getColumnCount() - 1;
            }
        };
        studentsTable = new JTable(studentsModel);
        Ui.beautifyTable(studentsTable);
        studentsSorter = new TableRowSorter<>(studentsModel);
        studentsTable.setRowSorter(studentsSorter);

        studentsSearchField = Ui.createSearchField("Search students");
        attachSearchFilter(studentsSearchField, studentsSorter);

        JLabel heading = headingLabel("Gradebook");
        
        // Add info label about grading
        JLabel infoLabel = new JLabel("Enter scores out of 100 for each component. Final grade is calculated using component percentages.");
        infoLabel.setFont(Ui.Metrics.FONT_BASE.deriveFont(Font.PLAIN, 11f));
        infoLabel.setForeground(Ui.Colors.TEXT_MUTED);
        infoLabel.setToolTipText("Example: If Quiz is 20%, enter 85 (not 17). The system calculates: 85 × 20% = 17 points.");

        // Section selector dropdown
        sectionSelectorCombo = new JComboBox<>();
        sectionSelectorCombo.addItem("-- Select Section --");
        sectionSelectorCombo.setEditable(false);
        Ui.styleFilterPill(sectionSelectorCombo);
        sectionSelectorCombo.setPreferredSize(new Dimension(250, 32));
        sectionSelectorCombo.addActionListener(e -> {
            String selected = (String) sectionSelectorCombo.getSelectedItem();
            if (selected != null && !selected.equals("-- Select Section --")) {
                // Extract section ID from "Section ID - Course Code" format
                try {
                    int sectionId = Integer.parseInt(selected.substring(0, selected.indexOf(" - ")).trim());
                    // Find the course code from sections table
                    for (int i = 0; i < sectionsModel.getRowCount(); i++) {
                        int modelSectionId = (Integer) sectionsModel.getValueAt(i, 0);
                        if (modelSectionId == sectionId) {
                            String courseCode = (String) sectionsModel.getValueAt(i, 1);
                            // Update selection
                            studentsModel.setRowCount(0);
                            courseComponents.clear();
                            selectedSectionId = sectionId;
                            selectedCourseCode = courseCode;
                            updateCourseComponents();
                            rebuildStudentsTable();
                            refreshStudents();
                            updateAverageLabel();
                            // Also select in sections table
                            sectionsTable.clearSelection();
                            for (int j = 0; j < sectionsTable.getRowCount(); j++) {
                                int viewSectionId = (Integer) sectionsTable.getValueAt(j, 0);
                                if (viewSectionId == sectionId) {
                                    sectionsTable.setRowSelectionInterval(j, j);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                } catch (Exception ex) {
                    // Ignore parsing errors
                }
            }
        });

        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);
        
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);
        topRow.add(heading);
        topRow.add(Box.createHorizontalStrut(16));
        topRow.add(new JLabel("Section:"));
        topRow.add(sectionSelectorCombo);
        
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottomRow.setOpaque(false);
        bottomRow.add(infoLabel);
        
        headerLeft.add(topRow);
        headerLeft.add(Box.createVerticalStrut(4));
        headerLeft.add(bottomRow);

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.add(headerLeft, BorderLayout.WEST);
        header.add(studentsSearchField, BorderLayout.CENTER);

        JButton saveBtn = new JButton("Save Scores");
        Ui.styleSecondaryButton(saveBtn);
        saveBtn.setMnemonic('S');
        saveBtn.setToolTipText("Save the edited scores (Alt+S)");
        saveBtn.addActionListener(e -> saveScores());
        registerMaintenanceAwareButton(saveBtn);

        JButton computeBtn = new JButton("Compute Final Grades");
        Ui.stylePrimaryButton(computeBtn);
        computeBtn.setMnemonic('C');
        computeBtn.setToolTipText("Compute final grades for this section (Alt+C)");
        computeBtn.addActionListener(e -> computeFinalGrades());
        registerMaintenanceAwareButton(computeBtn);

        JButton exportBtn = new JButton("Export CSV");
        Ui.styleSecondaryButton(exportBtn);
        exportBtn.setMnemonic('E');
        exportBtn.setToolTipText("Export gradebook to CSV (Alt+E)");
        exportBtn.addActionListener(e -> exportGrades());

        JPanel actions = actionBar();
        actions.add(exportBtn);
        actions.add(saveBtn);
        actions.add(computeBtn);

        JScrollPane scrollPane = scrollPane(studentsTable);

        JPanel inner = new JPanel(new BorderLayout(12, 12));
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);
        inner.add(actions, BorderLayout.SOUTH);

        return wrapInCard(inner);
    }

    private JLabel headingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Ui.Metrics.FONT_SUBHEADING);
        label.setForeground(Ui.Colors.TEXT_HEADING);
        return label;
    }

    private JScrollPane scrollPane(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(Ui.Colors.CARD);
        return pane;
    }

    private JPanel actionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        return panel;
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

    private void refreshSections() {
        // Clear old data first
        sectionsModel.setRowCount(0);
        studentsModel.setRowCount(0);
        selectedSectionId = -1;
        selectedCourseCode = null;
        courseComponents.clear();
        
        // Fetch new sections for current semester/year
        var sections = InstructorService.getMySections(currentSemester, currentYear);
        for (var section : sections) {
            sectionsModel.addRow(new Object[]{
                section.getId(),
                section.getCourseCode(),
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity()
            });
        }
        
        // Update section selector in gradebook tab
        if (sectionSelectorCombo != null) {
            sectionSelectorCombo.removeAllItems();
            sectionSelectorCombo.addItem("-- Select Section --");
            for (var section : sections) {
                sectionSelectorCombo.addItem(section.getId() + " - " + section.getCourseCode());
            }
        }
        
        if (sectionsTable.getRowCount() > 0) {
            // Select first section and update gradebook
            sectionsTable.setRowSelectionInterval(0, 0);
            // Manually trigger update (selection listener might not fire on programmatic selection)
            int modelRow = sectionsTable.convertRowIndexToModel(0);
            int newSectionId = (Integer) sectionsModel.getValueAt(modelRow, 0);
            String newCourseCode = (String) sectionsModel.getValueAt(modelRow, 1);
            
            // Validate section exists before showing students
            try {
                if (ErpDAO.sectionExists(newSectionId)) {
                    selectedSectionId = newSectionId;
                    selectedCourseCode = newCourseCode;
                    // Update section selector
                    if (sectionSelectorCombo != null) {
                        sectionSelectorCombo.setSelectedItem(newSectionId + " - " + newCourseCode);
                    }
                    updateCourseComponents();
                    rebuildStudentsTable();
                    refreshStudents();
                    updateAverageLabel();
                } else {
                    // Section doesn't exist - clear everything
                    selectedSectionId = -1;
                    selectedCourseCode = null;
                    courseComponents.clear();
                    rebuildStudentsTable();
                    studentsModel.setRowCount(0);
                    sectionAverageLabel.setText("Average: --");
                }
            } catch (Exception e) {
                // On error, clear everything
                selectedSectionId = -1;
                selectedCourseCode = null;
                courseComponents.clear();
                rebuildStudentsTable();
                studentsModel.setRowCount(0);
                sectionAverageLabel.setText("Average: --");
            }
        } else {
            // No sections - clear everything and show empty state
            rebuildStudentsTable(); // Rebuild with default columns
            studentsModel.setRowCount(0);
            sectionAverageLabel.setText("Average: --");
        }
        updateMaintenanceBanner();
    }

    private void updateCourseComponents() {
        courseComponents.clear();
        if (selectedCourseCode != null) {
            try {
                courseComponents = ErpDAO.getCourseComponents(selectedCourseCode);
                // If no components defined, use defaults
                if (courseComponents.isEmpty()) {
                    courseComponents = new java.util.LinkedHashMap<>();
                    courseComponents.put("QUIZ", 20.0);
                    courseComponents.put("MIDTERM", 30.0);
                    courseComponents.put("END_SEM", 50.0);
                }
            } catch (Exception e) {
                // Use defaults on error
                courseComponents = new java.util.LinkedHashMap<>();
                courseComponents.put("QUIZ", 20.0);
                courseComponents.put("MIDTERM", 30.0);
                courseComponents.put("END_SEM", 50.0);
            }
        }
    }
    
    private void rebuildStudentsTable() {
        // Build column names: fixed columns + component columns + final grade
        java.util.List<String> columnNames = new java.util.ArrayList<>();
        columnNames.add("Roll No");
        columnNames.add("Student ID");
        columnNames.add("Program");
        
        // Add component columns (use course components if available, otherwise defaults)
        if (courseComponents.isEmpty()) {
            // Use default components if none defined
            courseComponents.put("QUIZ", 20.0);
            courseComponents.put("MIDTERM", 30.0);
            courseComponents.put("END_SEM", 50.0);
        }
        columnNames.addAll(courseComponents.keySet());
        columnNames.add("Final Grade");
        
        // Create new model with correct columns
        studentsModel = new DefaultTableModel(columnNames.toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                int fixedCols = 3;
                return column >= fixedCols && column < getColumnCount() - 1;
            }
        };
        studentsTable.setModel(studentsModel);
        studentsSorter = new TableRowSorter<>(studentsModel);
        studentsTable.setRowSorter(studentsSorter);
        
        // Reattach search filter after rebuilding
        if (studentsSearchField != null) {
            attachSearchFilter(studentsSearchField, studentsSorter);
        }
        
        // Align numeric columns (all except first 3)
        java.util.List<Integer> numericCols = new java.util.ArrayList<>();
        for (int i = 3; i < columnNames.size(); i++) {
            numericCols.add(i);
        }
        alignNumericColumns(studentsTable, numericCols);
    }
    
    private void refreshStudents() {
        studentsModel.setRowCount(0);
        if (selectedSectionId <= 0) {
            return;
        }
        
        // Validate that the section still exists and is valid
        try {
            if (!ErpDAO.sectionExists(selectedSectionId)) {
                // Section no longer exists - clear selection
                selectedSectionId = -1;
                selectedCourseCode = null;
                courseComponents.clear();
                rebuildStudentsTable();
                sectionAverageLabel.setText("Average: --");
                return;
            }
        } catch (Exception e) {
            // On error, clear and return
            selectedSectionId = -1;
            selectedCourseCode = null;
            courseComponents.clear();
            rebuildStudentsTable();
            sectionAverageLabel.setText("Average: --");
            return;
        }
        
        var enrollments = InstructorService.getSectionStudents(selectedSectionId);
        for (var enrollment : enrollments) {
            try {
                var grades = ErpDAO.getEnrollmentGrades(enrollment.getEnrollmentId());
                
                // Build row data: fixed columns + component scores + final grade
                java.util.List<Object> rowData = new java.util.ArrayList<>();
                rowData.add(enrollment.getRollNo());
                rowData.add(enrollment.getStudentId());
                rowData.add(enrollment.getProgram());
                
                // Add scores for each component
                java.util.Map<String, Double> scores = new java.util.LinkedHashMap<>();
                for (String component : courseComponents.keySet()) {
                    scores.put(component, null);
                }
                Double finalGrade = null;
                for (Grade g : grades) {
                    String component = g.getComponent();
                    for (String compName : courseComponents.keySet()) {
                        if (compName.equalsIgnoreCase(component)) {
                            scores.put(compName, g.getScore());
                            break;
                        }
                    }
                    if (g.getFinalGrade() != null) {
                        finalGrade = g.getFinalGrade();
                    }
                }
                
                // Add component scores to row
                for (String component : courseComponents.keySet()) {
                    Double score = scores.get(component);
                    rowData.add(score != null ? String.format("%.2f", score) : "");
                }
                
                // Add final grade
                rowData.add(finalGrade != null ? String.format("%.2f", finalGrade) : "");
                
                studentsModel.addRow(rowData.toArray());
            } catch (Exception ignore) {
                // Skip enrollment if grades fail to load
            }
        }
    }

    private void updateAverageLabel() {
        if (selectedSectionId <= 0) {
            sectionAverageLabel.setText("Average: --");
            return;
        }
        double avg = InstructorService.getSectionAverage(selectedSectionId);
        sectionAverageLabel.setText("Average: " + String.format("%.2f", avg));
    }

    private void saveScores() {
        if (!AccessControl.canWrite()) {
            JOptionPane.showMessageDialog(this,
                AccessControl.getMaintenanceMessage() != null ?
                    AccessControl.getMaintenanceMessage() : "Cannot modify in maintenance mode",
                "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedSectionId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        var enrollments = InstructorService.getSectionStudents(selectedSectionId);
        if (enrollments.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No enrolled students to update.", "Nothing to save", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int saved = 0;
        java.util.List<String> componentNames = new java.util.ArrayList<>(courseComponents.keySet());
        for (int row = 0; row < studentsModel.getRowCount(); row++) {
            if (row >= enrollments.size()) {
                continue;
            }
            var enrollment = enrollments.get(row);
            int enrollmentId = enrollment.getEnrollmentId();
            // Save scores for each component (starting at column 3)
            for (int i = 0; i < componentNames.size(); i++) {
                int column = 3 + i;
                String componentName = componentNames.get(i);
                saved += persistScore(enrollmentId, row, column, componentName);
            }
        }
        JOptionPane.showMessageDialog(this, "Saved " + saved + " score entries.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        refreshStudents();
    }

    private int persistScore(int enrollmentId, int row, int column, String component) {
        Object value = studentsModel.getValueAt(row, column);
        if (value == null || value.toString().isBlank()) {
            return 0;
        }
        try {
            double score = Double.parseDouble(value.toString());
            ServiceResult result = InstructorService.enterScore(enrollmentId, component, score, selectedSectionId);
            return result.isSuccess() ? 1 : 0;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void computeFinalGrades() {
        if (!AccessControl.canWrite()) {
            JOptionPane.showMessageDialog(this,
                AccessControl.getMaintenanceMessage() != null ?
                    AccessControl.getMaintenanceMessage() : "Cannot modify in maintenance mode",
                "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedSectionId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Save any unsaved edits first to prevent data loss
        int saved = 0;
        var enrollments = InstructorService.getSectionStudents(selectedSectionId);
        if (!enrollments.isEmpty()) {
            java.util.List<String> componentNames = new java.util.ArrayList<>(courseComponents.keySet());
            for (int row = 0; row < studentsModel.getRowCount(); row++) {
                if (row >= enrollments.size()) {
                    continue;
                }
                var enrollment = enrollments.get(row);
                int enrollmentId = enrollment.getEnrollmentId();
                // Save scores for each component (starting at column 3)
                for (int i = 0; i < componentNames.size(); i++) {
                    int column = 3 + i;
                    String componentName = componentNames.get(i);
                    saved += persistScore(enrollmentId, row, column, componentName);
                }
            }
        }
        
        // Now compute final grades
        int computed = 0;
        for (var enrollment : enrollments) {
            var result = InstructorService.computeFinalGrade(enrollment.getEnrollmentId());
            if (result.isSuccess()) {
                computed++;
            }
        }
        
        String message = "Computed final grades for " + computed + " student(s).";
        if (saved > 0) {
            message += " Saved " + saved + " score entries before computing.";
        }
        JOptionPane.showMessageDialog(this, message, "Complete", JOptionPane.INFORMATION_MESSAGE);
        refreshStudents();
    }

    private void exportGrades() {
        if (selectedSectionId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Grade Sheet");
        chooser.setSelectedFile(new File("grades.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ExportUtil.exportGradesCSV(selectedSectionId, chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Grades exported successfully.", "Export complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error exporting grades: " + e.getMessage(), "Export error", JOptionPane.ERROR_MESSAGE);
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
}

