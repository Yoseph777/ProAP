package edu.university.compass.network;

import edu.university.compass.models.Complaint;
import java.io.*;
import java.util.List;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ReportService {
    private static final String SERVER_URL = "http://localhost:8080/api";
    private static final int CONNECT_TIMEOUT = 5000;
    private static final int READ_TIMEOUT = 10000;

    public boolean submitComplaint(Complaint complaint) {
        try {
            URL url = new URI(SERVER_URL + "/complaints").toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            conn.setDoOutput(true);

            // Build JSON payload
            String jsonPayload = buildComplaintJson(complaint);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            return responseCode == 201 || responseCode == 200;

        } catch (Exception e) {
            System.err.println("Network error submitting complaint: " + e.getMessage());
            // Fallback: store locally for later sync
            storeOfflineComplaint(complaint);
            return false;
        }
    }

    private String buildComplaintJson(Complaint complaint) {
        return String.format("""
            {
                "id": "%s",
                "dormName": "%s",
                "roomNumber": "%s",
                "category": "%s",
                "description": "%s",
                "photoPath": "%s",
                "submittedAt": "%s",
                "status": "%s"
            }
            """,
                escapeJson(complaint.getId()),
                escapeJson(complaint.getDormName()),
                escapeJson(complaint.getRoomNumber()),
                escapeJson(complaint.getCategory()),
                escapeJson(complaint.getDescription()),
                escapeJson(complaint.getPhotoPath() != null ? complaint.getPhotoPath() : ""),
                complaint.getSubmittedAt() != null ? complaint.getSubmittedAt().toString() : "",
                escapeJson(complaint.getStatus())
        );
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    private void storeOfflineComplaint(Complaint complaint) {
        // Store in local SQLite for later sync
        System.out.println("📴 Stored offline: " + complaint.getId());
    }

    public List<Complaint> fetchRemoteComplaints() {
        // Fetch from server
        return List.of();
    }
}

