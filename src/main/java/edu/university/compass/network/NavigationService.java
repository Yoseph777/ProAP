// Navigation Service using OSRM/Mapbox
package edu.university.compass.network;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class NavigationService {
    private final HttpClient httpClient;
    private static final String OSRM_URL = "http://router.project-osrm.org/route/v1/foot/";

    public NavigationService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public record NavPoint(double lat, double lon) {}
    public record RouteStep(String instruction, double distance, double duration) {}

    public List<RouteStep> getWalkingRoute(double startLat, double startLon,
                                           double endLat, double endLon) {
        try {
            String url = String.format("%s%f,%f;%f,%f?steps=true&geometries=geojson",
                    OSRM_URL, startLon, startLat, endLon, endLat);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            return parseRouteResponse(response.body());

        } catch (Exception e) {
            System.err.println("Navigation error: " + e.getMessage());
            return List.of();
        }
    }

    private List<RouteStep> parseRouteResponse(String jsonBody) {
        List<RouteStep> steps = new ArrayList<>();

        try (JsonReader reader = Json.createReader(new StringReader(jsonBody))) {
            JsonObject root = reader.readObject();
            JsonArray routes = root.getJsonArray("routes");

            if (routes != null && !routes.isEmpty()) {
                JsonObject route = routes.getJsonObject(0);
                JsonArray legs = route.getJsonArray("legs");

                if (legs != null && !legs.isEmpty()) {
                    JsonArray routeSteps = legs.getJsonObject(0).getJsonArray("steps");
                    if (routeSteps != null) {
                        for (int i = 0; i < routeSteps.size(); i++) {
                            JsonObject step = routeSteps.getJsonObject(i);
                            steps.add(new RouteStep(
                                    step.getJsonObject("maneuver") != null
                                            ? step.getJsonObject("maneuver").getString("instruction", "Continue")
                                            : "Continue",
                                    step.getJsonNumber("distance").doubleValue(),
                                    step.getJsonNumber("duration").doubleValue()
                            ));
                        }
                    }
                }
            }
        }
        return steps;
    }
}