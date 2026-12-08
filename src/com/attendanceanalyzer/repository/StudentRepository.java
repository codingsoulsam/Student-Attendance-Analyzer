
package com.attendanceanalyzer.repository;

import com.attendanceanalyzer.database.DatabaseConnection;
import com.attendanceanalyzer.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

    public void addStudent(Student student) throws SQLException {
        String sql = """
                INSERT INTO student
                (roll_no, full_name, email, department, academic_year)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getAcademicYear());

            ps.executeUpdate();
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT student_id, roll_no, full_name, email,
                       department, academic_year
                FROM student
                ORDER BY student_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }

        return students;
    }

    public List<Student> searchStudents(String keyword)
            throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT student_id, roll_no, full_name, email,
                       department, academic_year
                FROM student
                WHERE roll_no LIKE ?
                   OR full_name LIKE ?
                   OR email LIKE ?
                ORDER BY student_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }

        return students;
    }

    public void updateStudent(Student student) throws SQLException {
        String sql = """
                UPDATE student
                SET roll_no = ?, full_name = ?, email = ?,
                    department = ?, academic_year = ?
                WHERE student_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getAcademicYear());
            ps.setInt(6, student.getStudentId());

            ps.executeUpdate();
        }
    }

    public void deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM student WHERE student_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("student_id"),
                rs.getString("roll_no"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getInt("academic_year")
        );
    }
}
