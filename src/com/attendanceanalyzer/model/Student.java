
package com.attendanceanalyzer.model;

public class Student {

    private int studentId;
    private String rollNo;
    private String fullName;
    private String email;
    private String department;
    private int academicYear;

    public Student(int studentId, String rollNo, String fullName,
                   String email, String department, int academicYear) {
        this.studentId = studentId;
        this.rollNo = rollNo;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.academicYear = academicYear;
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

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }
}
