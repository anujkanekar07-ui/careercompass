package com.careercompass.model;

import java.util.Date;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * Application model representing a student's submission to an internship opening.
 */
public class Application {
    private int id;
    private int studentId;
    private int internshipId;
    private String status; // 'APPLIED', 'UNDER_REVIEW', 'INTERVIEW_SCHEDULED', 'ACCEPTED', 'REJECTED'
    private Date appliedAt;
    private String notes;
    private Internship internship;

    public Application() {
        this.status = "APPLIED";
        this.appliedAt = new Date();
    }

    public Application(int id, int studentId, int internshipId, String status, Date appliedAt, String notes) {
        this.id = id;
        this.studentId = studentId;
        this.internshipId = internshipId;
        this.status = (status != null) ? status.toUpperCase() : "APPLIED";
        this.appliedAt = (appliedAt != null) ? appliedAt : new Date();
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getInternshipId() {
        return internshipId;
    }

    public void setInternshipId(int internshipId) {
        this.internshipId = internshipId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(Date appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Internship getInternship() {
        return internship;
    }

    public void setInternship(Internship internship) {
        this.internship = internship;
    }
}
