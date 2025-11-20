package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.auth.Session;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service layer for Instructor operations
 */
public class InstructorService {
    private static final Logger logger = LoggerFactory.getLogger(InstructorService.class);

    // Default weights: QUIZ=20%, MIDTERM=30%, END_SEM=50% (used as fallback if course has no components)
    private static final double QUIZ_WEIGHT = 0.20;
    private static final double MIDTERM_WEIGHT = 0.30;
    private static final double END_SEM_WEIGHT = 0.50;

    public static List<Section> getMySections(String semester, int year) {
        Session session = Session.getInstance();
        if (!session.isInstructor()) {
            return List.of();
        }
        try {
            return ErpDAO.getInstructorSections(session.getUserId(), semester, year);
        } catch (SQLException e) {
            logger.error("Error getting instructor sections", e);
            return List.of();
        }
    }

    public static ServiceResult enterScore(int enrollmentId, String component, Double score, int sectionId) {
        Session session = Session.getInstance();
        if (!session.isInstructor()) {
            return ServiceResult.error("Only instructors can enter scores");
        }

        if (!AccessControl.canWrite()) {
            return ServiceResult.error(AccessControl.getMaintenanceMessage() != null ?
                AccessControl.getMaintenanceMessage() : "Cannot modify grades in maintenance mode");
        }

        // Verify instructor owns this section
        if (!AccessControl.canAccessSection(sectionId)) {
            return ServiceResult.error("Not your section");
        }

        try {
            // Validate score
            if (score < 0 || score > 100) {
                return ServiceResult.error("Score must be between 0 and 100");
            }

            ErpDAO.saveGrade(enrollmentId, component, score);

            // Auto-compute final grade if all components are present
            computeFinalGrade(enrollmentId);

            return ServiceResult.success("Score saved successfully");
        } catch (SQLException e) {
            logger.error("Error saving score", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult computeFinalGrade(int enrollmentId) {
        try {
            // Get course code for this enrollment
            String courseCode = ErpDAO.getCourseCodeFromEnrollment(enrollmentId);
            if (courseCode == null) {
                return ServiceResult.error("Course not found for this enrollment");
            }
            
            // Get course-specific components
            Map<String, Double> components = ErpDAO.getCourseComponents(courseCode);
            
            // If no components defined, use default weights
            boolean useDefaults = components.isEmpty();
            if (useDefaults) {
                components = Map.of(
                    "QUIZ", QUIZ_WEIGHT * 100.0,
                    "MIDTERM", MIDTERM_WEIGHT * 100.0,
                    "END_SEM", END_SEM_WEIGHT * 100.0
                );
            }
            
            List<Grade> grades = ErpDAO.getEnrollmentGrades(enrollmentId);
            
            // Collect scores for each component
            Map<String, Double> scores = new java.util.LinkedHashMap<>();
            for (String componentName : components.keySet()) {
                scores.put(componentName, null);
            }
            
            for (Grade g : grades) {
                String component = g.getComponent();
                // Match component name (case-insensitive)
                for (String compName : components.keySet()) {
                    if (compName.equalsIgnoreCase(component)) {
                        scores.put(compName, g.getScore());
                        break;
                    }
                }
            }

            // Check if all required components have scores
            boolean allPresent = true;
            List<String> missing = new java.util.ArrayList<>();
            for (Map.Entry<String, Double> entry : scores.entrySet()) {
                if (entry.getValue() == null) {
                    allPresent = false;
                    missing.add(entry.getKey());
                }
            }

            if (!allPresent) {
                String componentList = String.join(", ", missing);
                return ServiceResult.error("Missing scores for: " + componentList);
            }

            // Compute final grade using course-specific weights
            double finalGrade = 0.0;
            for (Map.Entry<String, Double> entry : scores.entrySet()) {
                String componentName = entry.getKey();
                Double score = entry.getValue();
                Double percentage = components.get(componentName);
                finalGrade += score * (percentage / 100.0);
            }

            ErpDAO.updateFinalGrade(enrollmentId, finalGrade);
            return ServiceResult.success("Final grade computed: " + String.format("%.2f", finalGrade));

        } catch (SQLException e) {
            logger.error("Error computing final grade", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static List<ErpDAO.EnrollmentInfo> getSectionStudents(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isInstructor()) {
            return List.of();
        }

        if (!AccessControl.canAccessSection(sectionId)) {
            return List.of();
        }

        try {
            return ErpDAO.getSectionEnrollments(sectionId);
        } catch (SQLException e) {
            logger.error("Error getting section students", e);
            return List.of();
        }
    }

    public static List<ErpDAO.GradeInfo> getSectionGrades(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isInstructor()) {
            return List.of();
        }

        if (!AccessControl.canAccessSection(sectionId)) {
            return List.of();
        }

        // Placeholder until section grade aggregation is implemented
        return List.of();
    }

    public static double getSectionAverage(int sectionId) {
        try {
            var enrollments = ErpDAO.getSectionEnrollments(sectionId);
            double sum = 0;
            int count = 0;

            for (var enrollment : enrollments) {
                var grades = ErpDAO.getEnrollmentGrades(enrollment.getEnrollmentId());
                for (var grade : grades) {
                    if (grade.getFinalGrade() != null) {
                        sum += grade.getFinalGrade();
                        count++;
                    }
                }
            }

            return count > 0 ? sum / count : 0.0;
        } catch (SQLException e) {
            logger.error("Error computing section average", e);
            return 0.0;
        }
    }

    public static Instructor getInstructorProfile() {
        Session session = Session.getInstance();
        if (!session.isInstructor()) {
            return null;
        }
        try {
            return ErpDAO.getInstructor(session.getUserId());
        } catch (SQLException e) {
            logger.error("Error getting instructor profile", e);
            return null;
        }
    }
}

