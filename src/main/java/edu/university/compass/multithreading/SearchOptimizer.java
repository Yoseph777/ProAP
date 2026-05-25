// Search Optimizer using parallel streams and caching
package edu.university.compass.multithreading;

import edu.university.compass.models.DormLocation;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class SearchOptimizer {
    private final ConcurrentHashMap<String, List<DormLocation>> searchCache;
    private final List<DormLocation> allLocations;

    public SearchOptimizer(List<DormLocation> locations) {
        this.allLocations = Collections.unmodifiableList(locations);
        this.searchCache = new ConcurrentHashMap<>();
    }

    public List<DormLocation> parallelSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            return allLocations;
        }

        // Check cache first
        String cacheKey = query.toLowerCase().trim();
        if (searchCache.containsKey(cacheKey)) {
            return searchCache.get(cacheKey);
        }

        // Use parallel stream for fast search
        List<DormLocation> results = allLocations.parallelStream()
                .filter(dorm ->
                        dorm.getBuildingName().toLowerCase().contains(cacheKey) ||
                                dorm.getBuildingCode().toLowerCase().contains(cacheKey) ||
                                dorm.getFacilities().toLowerCase().contains(cacheKey)
                )
                .sorted(Comparator.comparing(DormLocation::getBuildingName))
                .collect(Collectors.toList());

        // Cache results
        searchCache.put(cacheKey, results);

        return results;
    }

    public List<DormLocation> filterByAvailability(int minAvailable) {
        return allLocations.parallelStream()
                .filter(d -> d.getAvailableRooms() >= minAvailable)
                .collect(Collectors.toList());
    }

    public Map<String, List<DormLocation>> groupByCampusZone() {
        return allLocations.parallelStream()
                .collect(Collectors.groupingByConcurrent(
                        DormLocation::getCampusZone
                ));
    }

    public void clearCache() {
        searchCache.clear();
    }
}