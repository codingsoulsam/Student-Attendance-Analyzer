
package com.attendanceanalyzer.model;

public class Course {
    private int courseId;
    private String courseName;
    private int semester;

    public Course(int courseId, String courseName, int semester) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.semester = semester;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getSemester() {
        return semester;
    }

    @Override
    public String toString() {
        return courseName + " (Semester " + semester + ")";
    }
}
