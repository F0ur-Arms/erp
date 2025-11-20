package edu.univ.erp.domain;

/**
 * Domain model for Grade
 */
public class Grade {
    private int id;
    private int enrollmentId;
    private String component; // "QUIZ", "MIDTERM", "END_SEM", etc.
    private Double score;
    private Double finalGrade;

    public Grade() {}

    public Grade(int id, int enrollmentId, String component, Double score, Double finalGrade) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.component = component;
        this.score = score;
        this.finalGrade = finalGrade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Double getFinalGrade() { return finalGrade; }
    public void setFinalGrade(Double finalGrade) { this.finalGrade = finalGrade; }
}

