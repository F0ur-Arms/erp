package edu.univ.erp.domain;

/**
 * Domain model for Enrollment
 */
public class Enrollment {
    private int id;
    private int studentId;
    private int sectionId;
    private String status; // "ENROLLED", "DROPPED", etc.

    public Enrollment() {}

    public Enrollment(int id, int studentId, int sectionId, String status) {
        this.id = id;
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

