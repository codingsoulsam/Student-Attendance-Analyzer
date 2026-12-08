
package com.attendanceanalyzer.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL ="jdbc:mysql://localhost:3306/attendance_analyzer";

    private static final String USER = "attendance_app";

    private static final String PASSWORD = "Temp_Attendance_2026!";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private DatabaseConnection() {
        // Prevent object creation.
    }
}
