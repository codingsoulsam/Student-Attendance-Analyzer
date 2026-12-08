
package com.attendanceanalyzer.repository;

import com.attendanceanalyzer.database.DatabaseConnection;
import com.attendanceanalyzer.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseRepository {

    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();

        String sql = """
            SELECT course_id, course_name, semester
            FROM course
            ORDER BY semester, course_name
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Course course = new Course(
                    resultSet.getInt("course_id"),
                    resultSet.getString("course_name"),
                    resultSet.getInt("semester")
                );

                courses.add(course);
            }
        }

        return courses;
    }
}
