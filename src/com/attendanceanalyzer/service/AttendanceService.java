
package com.attendanceanalyzer.service;

import com.attendanceanalyzer.repository.AttendanceRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

public class AttendanceService {

    private final AttendanceRepository repository =
            new AttendanceRepository();

    public void markAttendance(
            int courseId,
            LocalDate date,
            Map<Integer, String> statuses) throws SQLException {

        if (courseId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid course.");
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Please select an attendance date.");
        }

        if (statuses == null || statuses.isEmpty()) {
            throw new IllegalArgumentException(
                    "No students available to mark.");
        }

        for (Map.Entry<Integer, String> entry : statuses.entrySet()) {
            if (entry.getKey() == null || entry.getKey() <= 0) {
                throw new IllegalArgumentException("Invalid student ID.");
            }

            String status = entry.getValue();

            if (!"Present".equals(status)
                    && !"Absent".equals(status)) {
                throw new IllegalArgumentException(
                        "Each student must be marked Present or Absent.");
            }
        }

        repository.saveAttendance(courseId, date, statuses);
    }
}
