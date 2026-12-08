
package com.attendanceanalyzer.repository;

import com.attendanceanalyzer.database.DatabaseConnection;
import com.attendanceanalyzer.model.Attendance;
import com.attendanceanalyzer.model.AttendanceSummary;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AttendanceRepository {

    // Save a single attendance record
    public void saveAttendance(
            int studentId,
            int courseId,
            Date attendanceDate,
            String status) throws SQLException {

        if (studentId <= 0 || courseId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid student ID or course ID.");
        }

        if (attendanceDate == null) {
            throw new IllegalArgumentException(
                    "Attendance date cannot be null.");
        }

        if (!"Present".equals(status) && !"Absent".equals(status)) {
            throw new IllegalArgumentException(
                    "Status must be Present or Absent.");
        }

        String sql = """
            INSERT INTO attendance
                (student_id, course_id, attendance_date, status)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);
            statement.setDate(3, attendanceDate);
            statement.setString(4, status);

            statement.executeUpdate();
        }
    }

    // Save attendance for an entire class in one transaction
    public void saveAttendance(
            int courseId,
            LocalDate attendanceDate,
            Map<Integer, String> attendanceStatuses)
            throws SQLException {

        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        if (attendanceDate == null) {
            throw new IllegalArgumentException(
                    "Please select an attendance date.");
        }

        if (attendanceStatuses == null || attendanceStatuses.isEmpty()) {
            throw new IllegalArgumentException(
                    "No attendance records available to save.");
        }

        String sql = """
            INSERT INTO attendance
                (student_id, course_id, attendance_date, status)
            VALUES (?, ?, ?, ?)
            """;

        // Validate all records before starting the transaction
        for (Map.Entry<Integer, String> entry
                : attendanceStatuses.entrySet()) {

            Integer studentId = entry.getKey();
            String status = entry.getValue();

            if (studentId == null || studentId <= 0) {
                throw new IllegalArgumentException("Invalid student ID.");
            }

            if (!"Present".equals(status) && !"Absent".equals(status)) {
                throw new IllegalArgumentException(
                        "Status must be Present or Absent.");
            }
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean previousAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    for (Map.Entry<Integer, String> entry
                            : attendanceStatuses.entrySet()) {

                        statement.setInt(1, entry.getKey());
                        statement.setInt(2, courseId);
                        statement.setDate(
                                3, Date.valueOf(attendanceDate));
                        statement.setString(4, entry.getValue());

                        // Add each attendance record exactly once
                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;

            } finally {
                try {
                    connection.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                    // The connection will close automatically.
                }
            }
        }
    }

    // Calculate attendance totals for each student and course
    public List<AttendanceSummary> getAttendanceSummary()
            throws SQLException {

        List<AttendanceSummary> summaries = new ArrayList<>();

        String sql = """
            SELECT
                s.student_id,
                s.roll_no,
                s.full_name,
                c.course_name,
                COUNT(a.attendance_id) AS total_classes,
                COALESCE(
                    SUM(
                        CASE
                            WHEN a.status = 'Present' THEN 1
                            ELSE 0
                        END
                    ), 0
                ) AS present_classes
            FROM attendance a
            JOIN student s
                ON a.student_id = s.student_id
            JOIN course c
                ON a.course_id = c.course_id
            GROUP BY
                s.student_id,
                s.roll_no,
                s.full_name,
                c.course_id,
                c.course_name
            ORDER BY s.roll_no, c.course_name
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                summaries.add(new AttendanceSummary(
                        rs.getInt("student_id"),
                        rs.getString("roll_no"),
                        rs.getString("full_name"),
                        rs.getString("course_name"),
                        rs.getInt("total_classes"),
                        rs.getInt("present_classes")
                ));
            }
        }

        return summaries;
    }

    // Retrieve attendance records for a particular date and course
    public List<Attendance> getAttendanceByDateAndCourse(
            Date attendanceDate,
            int courseId) throws SQLException {

        if (attendanceDate == null || courseId <= 0) {
            throw new IllegalArgumentException(
                    "Valid attendance date and course ID are required.");
        }

        List<Attendance> records = new ArrayList<>();

        String sql = """
            SELECT
                a.attendance_id,
                a.student_id,
                s.roll_no,
                s.full_name,
                a.attendance_date,
                a.status
            FROM attendance a
            JOIN student s
                ON a.student_id = s.student_id
            WHERE a.attendance_date = ?
              AND a.course_id = ?
            ORDER BY s.roll_no
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, attendanceDate);
            statement.setInt(2, courseId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(new Attendance(
                            rs.getInt("attendance_id"),
                            rs.getInt("student_id"),
                            rs.getString("roll_no"),
                            rs.getString("full_name"),
                            rs.getDate("attendance_date").toLocalDate(),
                            rs.getString("status")
                    ));
                }
            }
        }

        return records;
    }
}
