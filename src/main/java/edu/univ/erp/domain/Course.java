package edu.univ.erp.domain;

/**
 * Domain model for Course
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int credits;
    private List<String> allowedBranches = new ArrayList<>();

    public Course() {}

    public Course(String code, String title, int credits, List<String> allowedBranches) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        if (allowedBranches != null) {
            for (String branch : allowedBranches) {
                if (branch != null && !branch.isBlank()) {
                    this.allowedBranches.add(branch.toUpperCase());
                }
            }
        }
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public List<String> getAllowedBranches() {
        return Collections.unmodifiableList(allowedBranches);
    }

    public void setAllowedBranches(List<String> branches) {
        this.allowedBranches = new ArrayList<>();
        if (branches != null) {
            for (String branch : branches) {
                if (branch != null && !branch.isBlank()) {
                    this.allowedBranches.add(branch.toUpperCase());
                }
            }
        }
    }

    public boolean allowsProgram(String program) {
        if (allowedBranches.isEmpty()) {
            return true;
        }
        if (allowedBranches.contains("ALL")) {
            return true;
        }
        if (program == null || program.isBlank()) {
            return false;
        }
        return allowedBranches.contains(program.toUpperCase());
    }

    public String allowedBranchesAsString() {
        if (allowedBranches.isEmpty()) {
            return "ALL";
        }
        return String.join(", ", allowedBranches);
    }
}

