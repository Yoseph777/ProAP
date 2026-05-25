// Maintenance Report Generator
package edu.university.compass.fileprocessing;

import edu.university.compass.models.Complaint;

import java.awt.List;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MaintenanceReportGenerator {

    public enum ReportFormat { PDF, CSV, HTML }

    public Path generateReport(java.awt.List<Complaint> complaints, ReportFormat format) {
        return switch (format) {
            case CSV -> generateCsvReport(complaints);
            case HTML -> generateHtmlReport(complaints);
            case PDF -> generatePdfReport(complaints);
        };
    }

    private Path generateCsvReport(java.awt.List<Complaint> complaints) {
        Path reportPath = Paths.get("reports/maintenance_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");

        try {
            Files.createDirectories(reportPath.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(reportPath)) {
                // Header
                writer.write("ID,Dormitory,Room,Category,Description,Status,Submitted At,Photo");
                writer.newLine();

                // Data rows
                for (Complaint c : complaints) {
                    writer.write(String.format("%s,%s,%s,%s,\"%s\",%s,%s,%s",
                            escapeCsv(c.getId()),
                            escapeCsv(c.getDormName()),
                            escapeCsv(c.getRoomNumber()),
                            escapeCsv(c.getCategory()),
                            escapeCsv(c.getDescription()),
                            c.getStatus(),
                            c.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            c.getPhotoPath() != null ? c.getPhotoPath() : ""
                    ));
                    writer.newLine();
                }
            }

            System.out.println("📄 CSV report generated: " + reportPath);
            return reportPath;

        } catch (IOException e) {
            System.err.println("Report generation failed: " + e.getMessage());
            return null;
        }
    }

    private Path generateHtmlReport(java.awt.List<Complaint> complaints) {
        Path reportPath = Paths.get("reports/maintenance_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html");

        StringBuilder html = new StringBuilder();
        html.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <title>COMPASS Maintenance Report</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    table { border-collapse: collapse; width: 100%%; }
                    th { background: #2196F3; color: white; padding: 10px; }
                    td { border: 1px solid #ddd; padding: 8px; }
                    .status-SUBMITTED { color: #FF9800; }
                    .status-IN_PROGRESS { color: #2196F3; }
                    .status-RESOLVED { color: #4CAF50; }
                    tr:nth-child(even) { background: #f2f2f2; }
                </style>
            </head>
            <body>
                <h1>🏢 COMPASS Maintenance Report</h1>
                <p>Generated: %s</p>
                <table>
                    <tr>
                        <th>ID</th><th>Dormitory</th><th>Room</th>
                        <th>Category</th><th>Description</th><th>Status</th>
                    </tr>
            """.formatted(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));

        for (Complaint c : complaints) {
            html.append(String.format("""
                <tr>
                    <td>%s</td><td>%s</td><td>%s</td>
                    <td>%s</td><td>%s</td>
                    <td class="status-%s">%s</td>
                </tr>
                """,
                    c.getId(), c.getDormName(), c.getRoomNumber(),
                    c.getCategory(), c.getDescription(),
                    c.getStatus(), c.getStatus()
            ));
        }

        html.append("</table></body></html>");

        try {
            Files.writeString(reportPath, html.toString());
            return reportPath;
        } catch (IOException e) {
            System.err.println("HTML report failed: " + e.getMessage());
            return null;
        }
    }

    private Path generatePdfReport(List<Complaint> complaints) {
        // Placeholder - would use iText or Apache PDFBox
        System.out.println("PDF generation requires additional library (iText/PDFBox)");
        return null;
    }

    private String escapeCsv(String value) {
        return value.replace("\"", "\"\"");
    }
}