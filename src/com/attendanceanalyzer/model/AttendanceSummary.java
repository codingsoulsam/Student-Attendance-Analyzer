
package com.attendanceanalyzer.model;

import java.io.Serializable;

public class AttendanceSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    private int studentId;
    private String rollNo;
    private String fullName;
    private String courseName;
    private int totalClasses;
    private int presentClasses;
    private double attendancePercentage;

    public AttendanceSummary(
            int studentId,
            String rollNo,
            String fullName,
            String courseName,
            int totalClasses,
            int presentClasses) {

        this.studentId = studentId;
        this.rollNo = rollNo;
        this.fullName = fullName;
        this.courseName = courseName;
        this.totalClasses = totalClasses;
        this.presentClasses = presentClasses;

        if (totalClasses > 0) {
            this.attendancePercentage =
                    (presentClasses * 100.0) / totalClasses;
        } else {
            this.attendancePercentage = 0.0;
        }
    }

    public int getStudentId() {
        return studentId;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getPresentClasses() {
        return presentClasses;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }
}