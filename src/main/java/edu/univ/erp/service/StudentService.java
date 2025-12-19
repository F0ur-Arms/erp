package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.auth.Session;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

// student service
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    public static ServiceResult registerForSection(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return ServiceResult.error("Only students can register for sections");
        }

        if (!AccessControl.canWrite()) {
            return ServiceResult.error(AccessControl.getMaintenanceMessage() != null ?
                AccessControl.getMaintenanceMessage() : "Cannot register in maintenance mode");
        }

        try {
            // Check if already enrolled
            if (ErpDAO.isEnrolled(session.getUserId(), sectionId)) {
                return ServiceResult.error("You are already enrolled in this section");
            }

            // Check if previously dropped - if so, re-enroll instead of creating new record
            boolean wasDropped = ErpDAO.hasDroppedEnrollment(session.getUserId(), sectionId);

            // Check capacity
            ErpDAO.SectionInfo section = getSectionInfo(sectionId);
            if (section == null) {
                return ServiceResult.error("Section not found");
            }

            Student student = getStudentProfile();
            if (student == null) {
                return ServiceResult.error("Unable to load student profile");
            }

            if (!section.isProgramAllowed(student.getProgram())) {
                return ServiceResult.error("This course is restricted to: " + section.allowedBranchesLabel());
            }

            ErpDAO.EnrollmentInfo conflictingEnrollment = findScheduleConflict(session.getUserId(), section);
            if (conflictingEnrollment != null) {
                return ServiceResult.error("Schedule clash with "
                    + conflictingEnrollment.getCourseCode()
                    + " (" + safeLabel(conflictingEnrollment.getDayTime()) + ")");
            }

            int enrolled = ErpDAO.getEnrolledCount(sectionId);
            if (enrolled >= section.getCapacity()) {
                return ServiceResult.error("Section is full");
            }

            // Check drop deadline (optional - you can enhance this)
            // For now, we'll allow registration

            // Enroll or re-enroll
            if (wasDropped) {
                ErpDAO.reEnrollStudent(session.getUserId(), sectionId);
                return ServiceResult.success("Successfully re-registered for section");
            } else {
                ErpDAO.enrollStudent(session.getUserId(), sectionId);
                return ServiceResult.success("Successfully registered for section");
            }

        } catch (SQLException e) {
            logger.error("Error registering for section", e);
            if (e.getMessage().contains("Duplicate entry") || e.getMessage().contains("unique_enrollment")) {
                return ServiceResult.error("You are already enrolled in this section");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult dropSection(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return ServiceResult.error("Only students can drop sections");
        }

        if (!AccessControl.canWrite()) {
            return ServiceResult.error(AccessControl.getMaintenanceMessage() != null ?
                AccessControl.getMaintenanceMessage() : "Cannot drop in maintenance mode");
        }

        try {
            // Check if enrolled
            if (!ErpDAO.isEnrolled(session.getUserId(), sectionId)) {
                return ServiceResult.error("You are not enrolled in this section");
            }

            // Check drop deadline
            String deadline = getDropDeadline();
            if (deadline != null) {
                LocalDate deadlineDate = LocalDate.parse(deadline);
                if (LocalDate.now().isAfter(deadlineDate)) {
                    return ServiceResult.error("Drop deadline (" + deadline + ") has passed");
                }
            }

            ErpDAO.dropEnrollment(session.getUserId(), sectionId);
            return ServiceResult.success("Successfully dropped section");

        } catch (SQLException e) {
            logger.error("Error dropping section", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static List<ErpDAO.SectionInfo> getAvailableSections(String semester, int year) {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return List.of();
        }
        try {
            Student student = getStudentProfile();
            if (student == null) {
                return List.of();
            }
            return ErpDAO.getSectionsWithDetails(semester, year).stream()
                .filter(section -> section.isProgramAllowed(student.getProgram()))
                .collect(Collectors.toList());
        } catch (SQLException e) {
            logger.error("Error getting sections", e);
            return List.of();
        }
    }

    public static List<ErpDAO.EnrollmentInfo> getMyEnrollments(String semester, int year) {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return List.of();
        }
        try {
            return ErpDAO.getStudentEnrollments(session.getUserId(), semester, year);
        } catch (SQLException e) {
            logger.error("Error getting enrollments", e);
            return List.of();
        }
    }

    public static List<ErpDAO.GradeInfo> getMyGrades() {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return List.of();
        }
        try {
            return ErpDAO.getStudentGrades(session.getUserId());
        } catch (SQLException e) {
            logger.error("Error getting grades", e);
            return List.of();
        }
    }

    public static Student getStudentProfile() {
        Session session = Session.getInstance();
        if (!session.isStudent()) {
            return null;
        }
        try {
            return ErpDAO.getStudent(session.getUserId());
        } catch (SQLException e) {
            logger.error("Error getting student profile", e);
            return null;
        }
    }

    private static ErpDAO.SectionInfo getSectionInfo(int sectionId) throws SQLException {
        var section = ErpDAO.getSection(sectionId);
        if (section == null) {
            return null;
        }
        // Get details
        var sections = ErpDAO.getSectionsWithDetails(section.getSemester(), section.getYear());
        return sections.stream()
            .filter(s -> s.getSectionId() == sectionId)
            .findFirst()
            .orElse(null);
    }

    private static String getDropDeadline() {
        try {
            return ErpDAO.getDropDeadline();
        } catch (SQLException e) {
            logger.error("Error getting drop deadline", e);
            return null;
        }
    }

    private static ErpDAO.EnrollmentInfo findScheduleConflict(int studentId, ErpDAO.SectionInfo targetSection) throws SQLException {
        String targetSlot = normalizeSlot(targetSection.getDayTime());
        if (targetSlot == null || targetSlot.isBlank()) {
            return null;
        }
        List<ErpDAO.EnrollmentInfo> currentEnrollments =
            ErpDAO.getStudentEnrollments(studentId, targetSection.getSemester(), targetSection.getYear());
        for (ErpDAO.EnrollmentInfo enrollment : currentEnrollments) {
            if (!"ENROLLED".equalsIgnoreCase(enrollment.getStatus())) {
                continue;
            }
            String existingSlot = normalizeSlot(enrollment.getDayTime());
            if (existingSlot != null && !existingSlot.isBlank() && existingSlot.equals(targetSlot)) {
                return enrollment;
            }
        }
        return null;
    }

    private static String normalizeSlot(String raw) {
        if (raw == null) {
            return null;
        }
        return raw.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    private static String safeLabel(String value) {
        return value == null || value.isBlank() ? "unspecified time" : value;
    }
}

