package edu.university.compass.web.controllers;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.database.LocationMetadataDAO;
import edu.university.compass.models.Complaint;
import edu.university.compass.models.DormLocation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class WebController {

    // In-memory cache for quick lookups (synced with DB)
    private final ConcurrentHashMap<String, Complaint> complaintCache = new ConcurrentHashMap<>();
    private final DormInventoryDAO dormDAO = new DormInventoryDAO();
    private final LocationMetadataDAO locationDAO = new LocationMetadataDAO();

    // ========== Complaint Endpoints ==========

    @PostMapping("/complaints")
    public ResponseEntity<Map<String, Object>> submitComplaint(
            @RequestBody Complaint complaint) {

        if (complaint.getId() == null || complaint.getId().isEmpty()) {
            complaint.setId("CMP-" + UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase());
        }

        if (complaint.getStatus() == null || complaint.getStatus().isEmpty()) {
            complaint.setStatus("SUBMITTED");
        }

        if (complaint.getSeverity() == null || complaint.getSeverity().isEmpty()) {
            complaint.setSeverity("low");
        }

        // Resolve dormitoryCode from dormName if code is missing
        if ((complaint.getDormitoryCode() == null || complaint.getDormitoryCode().isEmpty())
                && complaint.getDormName() != null && !complaint.getDormName().isEmpty()) {
            // Try to find the building by name
            List<DormLocation> dorms = dormDAO.getAllDormLocations();
            for (DormLocation d : dorms) {
                if (d.getBuildingName().equals(complaint.getDormName())) {
                    complaint.setDormitoryCode(d.getBuildingCode());
                    break;
                }
            }
        }

        // Resolve dormName from code if name is missing
        if ((complaint.getDormName() == null || complaint.getDormName().isEmpty())
                && complaint.getDormitoryCode() != null && !complaint.getDormitoryCode().isEmpty()) {
            DormLocation dorm = dormDAO.getDormByCode(complaint.getDormitoryCode());
            if (dorm != null) {
                complaint.setDormName(dorm.getBuildingName());
            }
        }

        // Persist to SQLite database
        boolean success = dormDAO.insertComplaint(complaint);

        if (success) {
            // Update in-memory cache
            complaintCache.put(complaint.getId(), complaint);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("complaintId", complaint.getId());
            response.put("message", "Complaint submitted successfully");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to persist complaint");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        // Fetch from SQLite database (persistent storage)
        List<Complaint> complaints = dormDAO.getAllComplaints();
        // Sync cache
        complaintCache.clear();
        complaints.forEach(c -> complaintCache.put(c.getId(), c));
        return ResponseEntity.ok(complaints);
    }

    @GetMapping("/complaints/{id}")
    public ResponseEntity<Complaint> getComplaint(@PathVariable String id) {
        // Try cache first, then DB
        Complaint complaint = complaintCache.get(id);
        if (complaint == null) {
            complaint = dormDAO.getComplaintById(id);
        }
        if (complaint == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(complaint);
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> statusUpdate) {

        String newStatus = statusUpdate.get("status");
        if (newStatus == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Status value required"));
        }

        // Update in SQLite database
        boolean success = dormDAO.updateComplaintStatus(id, newStatus);

        if (success) {
            // Update cache
            Complaint cached = complaintCache.get(id);
            if (cached != null) {
                cached.setStatus(newStatus);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("newStatus", newStatus);

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== Dormitory Endpoints ==========

    @GetMapping("/dormitories")
    public ResponseEntity<List<DormLocation>> getDormitories() {
        return ResponseEntity.ok(dormDAO.getAllDormLocations());
    }

    @GetMapping("/dormitories/{buildingCode}")
    public ResponseEntity<Map<String, Object>> getDormitoryDetail(
            @PathVariable String buildingCode) {

        Map<String, Object> detail = new HashMap<>();
        String geoJson = locationDAO.getGeoJsonForBuilding(buildingCode);

        detail.put("buildingCode", buildingCode);
        detail.put("geoJson", geoJson);
        detail.put("inventory", dormDAO.getRoomInventory(buildingCode));
        detail.put("complaints", dormDAO.getComplaintsByDormitory(buildingCode));

        return ResponseEntity.ok(detail);
    }

    // ========== Search Endpoint ==========

    @GetMapping("/search")
    public ResponseEntity<List<DormLocation>> search(
            @RequestParam String query) {

        List<DormLocation> allDorms = dormDAO.getAllDormLocations();
        List<DormLocation> results = allDorms.parallelStream()
                .filter(d -> d.getBuildingName().toLowerCase()
                        .contains(query.toLowerCase()) ||
                        d.getBuildingCode().toLowerCase()
                                .contains(query.toLowerCase()) ||
                        d.getCampusZone().toLowerCase()
                                .contains(query.toLowerCase()))
                .toList();

        return ResponseEntity.ok(results);
    }

    // ========== Photo Upload Endpoint ==========

    @PostMapping("/complaints/{id}/photo")
    public ResponseEntity<Map<String, Object>> uploadPhoto(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file) {

        Complaint complaint = dormDAO.getComplaintById(id);
        if (complaint == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            // Save file to uploads directory
            String fileName = "photo_" + System.currentTimeMillis() + "_" +
                    file.getOriginalFilename();
            java.nio.file.Path uploadPath = java.nio.file.Paths.get(
                    "uploads/photos/" + id + "/" + fileName);

            java.nio.file.Files.createDirectories(uploadPath.getParent());
            file.transferTo(uploadPath.toFile());

            // Update photo path in SQLite
            dormDAO.updateComplaintPhoto(id, uploadPath.toString());

            // Update cache
            complaintCache.computeIfPresent(id, (k, c) -> {
                c.setPhotoPath(uploadPath.toString());
                return c;
            });

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("photoPath", uploadPath.toString());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    // ========== Navigation Endpoint ==========

    @GetMapping("/navigate")
    public ResponseEntity<Map<String, Object>> getNavigation(
            @RequestParam double startLat,
            @RequestParam double startLon,
            @RequestParam double endLat,
            @RequestParam double endLon) {

        Map<String, Object> navigation = new HashMap<>();
        navigation.put("start", Map.of("lat", startLat, "lon", startLon));
        navigation.put("end", Map.of("lat", endLat, "lon", endLon));
        navigation.put("route", calculateRoute(startLat, startLon, endLat, endLon));

        return ResponseEntity.ok(navigation);
    }

    private List<Map<String, Object>> calculateRoute(
            double startLat, double startLon,
            double endLat, double endLon) {
        // Simplified route calculation
        // In production, would call OSRM/Mapbox API
        List<Map<String, Object>> steps = new ArrayList<>();

        double steps_count = 5;
        for (int i = 0; i < steps_count; i++) {
            double fraction = (double) i / (steps_count - 1);
            steps.add(Map.of(
                    "lat", startLat + (endLat - startLat) * fraction,
                    "lon", startLon + (endLon - startLon) * fraction,
                    "instruction", i == 0 ? "Start" :
                            i == steps_count - 1 ? "Arrive at destination" :
                                    "Continue straight"
            ));
        }

        return steps;
    }
}
