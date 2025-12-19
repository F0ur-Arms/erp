package edu.univ.erp.util;

import com.opencsv.CSVWriter;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Section;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility for exporting data to CSV and PDF
 */
public class ExportUtil {

    /**
     * Export transcript to CSV
     */
    public static void exportTranscriptCSV(int studentId, String filePath) throws IOException {
        try {
            List<ErpDAO.GradeInfo> grades = ErpDAO.getStudentGrades(studentId);
            
            // group by course (courseCode + semester + year) to get unique final grades
            Map<String, ErpDAO.GradeInfo> courseFinalGrades = new LinkedHashMap<>();
            for (ErpDAO.GradeInfo grade : grades) {
                String key = grade.getCourseCode() + "|" + grade.getSemester() + "|" + grade.getYear();
                // only keep if has final grade and not already added
                if (grade.getFinalGrade() != null && !courseFinalGrades.containsKey(key)) {
                    courseFinalGrades.put(key, grade);
                }
            }
            
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
                writer.writeNext(new String[]{"Course Code", "Title", "Credits", "Semester", "Year", "Final Grade"});
                
                for (ErpDAO.GradeInfo grade : courseFinalGrades.values()) {
                    String finalGrade = grade.getFinalGrade() != null ? 
                        String.format("%.2f", grade.getFinalGrade()) : "N/A";
                    writer.writeNext(new String[]{
                        grade.getCourseCode(),
                        grade.getCourseTitle(),
                        String.valueOf(grade.getCredits()),
                        grade.getSemester(),
                        String.valueOf(grade.getYear()),
                        finalGrade
                    });
                }
            }
        } catch (SQLException e) {
            throw new IOException("Database error exporting transcript to CSV", e);
        } catch (Exception e) {
            throw new IOException("Error exporting transcript to CSV", e);
        }
    }

    /**
     * Export transcript to PDF
     */
    public static void exportTranscriptPDF(int studentId, String filePath) throws IOException, DocumentException {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new java.io.FileOutputStream(filePath));
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Academic Transcript", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            List<ErpDAO.GradeInfo> grades = ErpDAO.getStudentGrades(studentId);
            
            // group by course (courseCode + semester + year) to get unique final grades
            Map<String, ErpDAO.GradeInfo> courseFinalGrades = new LinkedHashMap<>();
            for (ErpDAO.GradeInfo grade : grades) {
                String key = grade.getCourseCode() + "|" + grade.getSemester() + "|" + grade.getYear();
                // only keep if has final grade and not already added
                if (grade.getFinalGrade() != null && !courseFinalGrades.containsKey(key)) {
                    courseFinalGrades.put(key, grade);
                }
            }
            
            // Create table
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2, 4, 1, 2, 1, 2});

            // Headers
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            table.addCell(new Phrase("Course Code", headerFont));
            table.addCell(new Phrase("Title", headerFont));
            table.addCell(new Phrase("Credits", headerFont));
            table.addCell(new Phrase("Semester", headerFont));
            table.addCell(new Phrase("Year", headerFont));
            table.addCell(new Phrase("Grade", headerFont));

            // Data rows
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA);
            for (ErpDAO.GradeInfo grade : courseFinalGrades.values()) {
                table.addCell(new Phrase(grade.getCourseCode(), dataFont));
                table.addCell(new Phrase(grade.getCourseTitle(), dataFont));
                table.addCell(new Phrase(String.valueOf(grade.getCredits()), dataFont));
                table.addCell(new Phrase(grade.getSemester(), dataFont));
                table.addCell(new Phrase(String.valueOf(grade.getYear()), dataFont));
                String finalGrade = grade.getFinalGrade() != null ? 
                    String.format("%.2f", grade.getFinalGrade()) : "N/A";
                table.addCell(new Phrase(finalGrade, dataFont));
            }

            document.add(table);
            document.close();
        } catch (SQLException e) {
            throw new IOException("Database error exporting transcript to PDF", e);
        } catch (Exception e) {
            throw new IOException("Error exporting transcript to PDF", e);
        }
    }

    /**
     * Export grades to CSV for instructor
     */
    public static void exportGradesCSV(int sectionId, String filePath) throws IOException {
        try {
            // get course code from section
            Section section = ErpDAO.getSection(sectionId);
            if (section == null) {
                throw new IOException("Section not found");
            }
            String courseCode = section.getCourseCode();
            
            // get course components (or use defaults)
            Map<String, Double> courseComponents = ErpDAO.getCourseComponents(courseCode);
            if (courseComponents.isEmpty()) {
                courseComponents = new LinkedHashMap<>();
                courseComponents.put("QUIZ", 20.0);
                courseComponents.put("MIDTERM", 30.0);
                courseComponents.put("END_SEM", 50.0);
            }
            
            List<ErpDAO.EnrollmentInfo> enrollments = ErpDAO.getSectionEnrollments(sectionId);
            
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
                // build header: fixed columns + component columns + final grade
                String[] header = new String[3 + courseComponents.size() + 1];
                header[0] = "Roll No";
                header[1] = "Student ID";
                header[2] = "Program";
                int idx = 3;
                for (String component : courseComponents.keySet()) {
                    header[idx++] = component;
                }
                header[idx] = "Final Grade";
                writer.writeNext(header);
                
                // export each enrollment
                for (ErpDAO.EnrollmentInfo enrollment : enrollments) {
                    List<edu.univ.erp.domain.Grade> grades = ErpDAO.getEnrollmentGrades(enrollment.getEnrollmentId());
                    
                    // collect scores for each component
                    Map<String, Double> scores = new LinkedHashMap<>();
                    for (String component : courseComponents.keySet()) {
                        scores.put(component, null);
                    }
                    Double finalGrade = null;
                    
                    for (edu.univ.erp.domain.Grade g : grades) {
                        String component = g.getComponent();
                        // match component name (case-insensitive)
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
                    
                    // build row data
                    String[] row = new String[3 + courseComponents.size() + 1];
                    row[0] = enrollment.getRollNo();
                    row[1] = String.valueOf(enrollment.getStudentId());
                    row[2] = enrollment.getProgram();
                    idx = 3;
                    for (String component : courseComponents.keySet()) {
                        Double score = scores.get(component);
                        row[idx++] = score != null ? String.format("%.2f", score) : "";
                    }
                    row[idx] = finalGrade != null ? String.format("%.2f", finalGrade) : "";
                    
                    writer.writeNext(row);
                }
            }
        } catch (SQLException e) {
            throw new IOException("Database error exporting grades to CSV", e);
        } catch (Exception e) {
            throw new IOException("Error exporting grades to CSV", e);
        }
    }
}

