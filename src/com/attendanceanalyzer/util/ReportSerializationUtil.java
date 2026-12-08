
package com.attendanceanalyzer.util;

import com.attendanceanalyzer.model.AttendanceSummary;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ReportSerializationUtil {

    public static void saveReport(
            List<AttendanceSummary> summaries,
            String filePath) throws IOException {

        try (ObjectOutputStream output =
                     new ObjectOutputStream(
                             new FileOutputStream(filePath))) {

            output.writeObject(new ArrayList<>(summaries));
        }
    }

    public static List<AttendanceSummary> loadReport(
            String filePath)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input =
                     new ObjectInputStream(
                             new FileInputStream(filePath))) {

            Object data = input.readObject();

            if (!(data instanceof List<?> list)) {
                throw new IOException("Invalid report file format.");
            }

            List<AttendanceSummary> summaries = new ArrayList<>();

            for (Object item : list) {
                if (!(item instanceof AttendanceSummary summary)) {
                    throw new IOException(
                            "Report file contains invalid data."
                    );
                }

                summaries.add(summary);
            }

            return summaries;
        }
    }

    private ReportSerializationUtil() {
        // Utility class
    }
}
