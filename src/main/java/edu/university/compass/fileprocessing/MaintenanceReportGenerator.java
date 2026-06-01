// Maintenance Report Generator
package edu.university.compass.fileprocessing;

import edu.university.compass.models.Complaint;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MaintenanceReportGenerator {

    public enum ReportFormat { PDF, CSV, HTML }

    public Path generateReport(List<Complaint> complaints, ReportFormat format) {
        return switch (format) {
            case CSV -> generateCsvReport(complaints);
            case HTML -> generateHtmlReport(complaints);
            case PDF -> generatePdfReport(complaints);
        };
    }

    private Path generateCsvReport(List<Complaint> complaints) {
        Path reportPath = Paths.get("reports/maintenance_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");

        try {
            Files.createDirectories(reportPath.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(reportPath)) {
                // Header
                writer.write("ID,Dormitory Code,Dormitory Name,Room,Category,Description,Severity,Status,Submitted At,Photo,Assigned To");
                writer.newLine();

                // Data rows
                for (Complaint c : complaints) {
                    writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            escapeCsv(c.getId()),
                            escapeCsv(c.getDormitoryCode()),
                            escapeCsv(c.getDormName()),
                            escapeCsv(c.getRoomNumber()),
                            escapeCsv(c.getCategory()),
                            escapeCsv(c.getDescription()),
                            escapeCsv(c.getSeverity() != null ? c.getSeverity() : "low"),
                            c.getStatus(),
                            c.getSubmittedAt() != null
                                    ? c.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "",
                            escapeCsv(c.getPhotoPath() != null ? c.getPhotoPath() : ""),
                            escapeCsv(c.getAssignedTo() != null ? c.getAssignedTo() : "")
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

    private Path generateHtmlReport(List<Complaint> complaints) {
        Path reportPath = Paths.get("reports/maintenance_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html");

        StringBuilder html = new StringBuilder();
        html.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <title>AASTU COMPASS Maintenance Report</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }
                    .container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
                    h1 { color: #1a237e; border-bottom: 2px solid #1a237e; padding-bottom: 10px; }
                    table { border-collapse: collapse; width: 100%%; margin-top: 15px; }
                    th { background: #1a237e; color: white; padding: 10px; text-align: left; }
                    td { border: 1px solid #ddd; padding: 8px; }
                    .status-SUBMITTED { color: #FF9800; font-weight: bold; }
                    .status-IN_PROGRESS { color: #2196F3; font-weight: bold; }
                    .status-RESOLVED { color: #4CAF50; font-weight: bold; }
                    .status-REJECTED { color: #f44336; font-weight: bold; }
                    .severity-high { color: #f44336; font-weight: bold; }
                    .severity-medium { color: #FF9800; }
                    .severity-low { color: #4CAF50; }
                    tr:nth-child(even) { background: #f2f2f2; }
                    tr:hover { background: #e3f2fd; }
                    .footer { margin-top: 20px; color: #666; font-size: 12px; text-align: center; }
                </style>
            </head>
            <body>
                <div class="container">
                <h1>🏗️ AASTU COMPASS Maintenance Report</h1>
                <p>Addis Ababa Science and Technology University</p>
                <p>Generated: %s</p>
                <table>
                    <tr>
                        <th>ID</th><th>Building</th><th>Room</th>
                        <th>Category</th><th>Severity</th><th>Description</th><th>Status</th>
                        <th>Assigned To</th>
                    </tr>
            """.formatted(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));

        for (Complaint c : complaints) {
            String buildingName = c.getDormName() != null ? c.getDormName() :
                    (c.getDormitoryCode() != null ? c.getDormitoryCode() : "N/A");
            String severity = c.getSeverity() != null ? c.getSeverity() : "low";
            String assignedTo = c.getAssignedTo() != null && !c.getAssignedTo().isEmpty()
                    ? c.getAssignedTo() : "Unassigned";

            html.append(String.format("""
                <tr>
                    <td>%s</td><td>%s</td><td>%s</td>
                    <td>%s</td><td class="severity-%s">%s</td>
                    <td>%s</td>
                    <td class="status-%s">%s</td>
                    <td>%s</td>
                </tr>
                """,
                    escapeHtml(c.getId()), escapeHtml(buildingName),
                    escapeHtml(c.getRoomNumber()),
                    escapeHtml(c.getCategory()), severity, severity,
                    escapeHtml(c.getDescription()),
                    c.getStatus(), c.getStatus(),
                    escapeHtml(assignedTo)
            ));
        }

        html.append("""
                </table>
                <div class="footer">
                    AASTU COMPASS — Complaint, Pathway, And Support Services<br>
                    Addis Ababa Science and Technology University © 2024
                </div>
                </div>
            </body></html>
        """);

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

    /**
     * Proper CSV escaping: wraps values containing commas, quotes, or newlines
     * in double quotes and escapes any double quotes within.
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        // If value contains comma, double quote, or newline, wrap in quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
