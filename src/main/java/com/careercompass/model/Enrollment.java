package com.careercompass.model;

import java.util.Date;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * Enrollment model representing a student taking a course to bridge skills.
 */
public class Enrollment {
    private int id;
    private int studentId;
    private int courseId;
    private String status; // 'ENROLLED', 'IN_PROGRESS', 'COMPLETED'
    private int progressPercent;
    private Date enrolledAt;
    private Date completedAt;
    private Course course;

    public Enrollment() {
        this.status = "ENROLLED";
        this.progressPercent = 0;
        this.enrolledAt = new Date();
    }

    public Enrollment(int id, int studentId, int courseId, String status, int progressPercent, Date enrolledAt, Date completedAt) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.status = (status != null) ? status.toUpperCase() : "ENROLLED";
        setProgressPercent(progressPercent);
        this.enrolledAt = (enrolledAt != null) ? enrolledAt : new Date();
        this.completedAt = completedAt;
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

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        if (progressPercent < 0) this.progressPercent = 0;
        else if (progressPercent > 100) this.progressPercent = 100;
        else this.progressPercent = progressPercent;
    }

    public Date getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(Date enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    public Date getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }
}
