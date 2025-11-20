package edu.univ.erp.util;

import com.opencsv.CSVWriter;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import edu.univ.erp.data.ErpDAO;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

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
            
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
                writer.writeNext(new String[]{"Course Code", "Title", "Credits", "Semester", "Year", "Final Grade"});
                
                for (ErpDAO.GradeInfo grade : grades) {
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
            for (ErpDAO.GradeInfo grade : grades) {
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
        } catch (Exception e) {
            throw new IOException("Error exporting transcript to PDF", e);
        }
    }

    /**
     * Export grades to CSV for instructor
     */
    public static void exportGradesCSV(int sectionId, String filePath) throws IOException {
        try {
            List<ErpDAO.EnrollmentInfo> enrollments = ErpDAO.getSectionEnrollments(sectionId);
            
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
                writer.writeNext(new String[]{"Roll No", "Student ID", "Program", "Quiz", "Midterm", "End-Sem", "Final Grade"});
                
                for (ErpDAO.EnrollmentInfo enrollment : enrollments) {
                    List<edu.univ.erp.domain.Grade> grades = ErpDAO.getEnrollmentGrades(enrollment.getEnrollmentId());
                    
                    Double quiz = null, midterm = null, endSem = null, finalGrade = null;
                    for (edu.univ.erp.domain.Grade g : grades) {
                        if ("QUIZ".equalsIgnoreCase(g.getComponent())) quiz = g.getScore();
                        else if ("MIDTERM".equalsIgnoreCase(g.getComponent())) midterm = g.getScore();
                        else if ("END_SEM".equalsIgnoreCase(g.getComponent())) endSem = g.getScore();
                        if (g.getFinalGrade() != null) finalGrade = g.getFinalGrade();
                    }
                    
                    writer.writeNext(new String[]{
                        enrollment.getRollNo(),
                        String.valueOf(enrollment.getStudentId()),
                        enrollment.getProgram(),
                        quiz != null ? String.format("%.2f", quiz) : "",
                        midterm != null ? String.format("%.2f", midterm) : "",
                        endSem != null ? String.format("%.2f", endSem) : "",
                        finalGrade != null ? String.format("%.2f", finalGrade) : ""
                    });
                }
            }
        } catch (Exception e) {
            throw new IOException("Error exporting grades to CSV", e);
        }
    }
}

