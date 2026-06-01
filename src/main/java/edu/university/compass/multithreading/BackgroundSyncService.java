package edu.university.compass.multithreading;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.models.Complaint;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class BackgroundSyncService {
    private ScheduledExecutorService scheduler;
    private final ExecutorService workerPool;
    private final AtomicBoolean isRunning;
    private final ObservableList<Complaint> syncedComplaints;

    private StatusUpdateListener statusListener;
    private ScheduledFuture<?> scheduledFuture;

    public interface StatusUpdateListener {
        void onSyncComplete(int updatedCount);
        void onSyncError(String error);
    }

    public BackgroundSyncService() {
        this.scheduler = createScheduler();
        this.workerPool = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "COMPASS-Worker");
            t.setDaemon(true);
            return t;
        });
        this.isRunning = new AtomicBoolean(false);
        this.syncedComplaints = FXCollections.observableArrayList();
    }

    private ScheduledExecutorService createScheduler() {
        return Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "COMPASS-Sync");
            t.setDaemon(true);
            return t;
        });
    }

    public void startPeriodicSync(long intervalSeconds) {
        if (isRunning.get()) {
            // Cancel the existing scheduled task if any
            if (scheduledFuture != null) {
                scheduledFuture.cancel(false);
            }
        }
        isRunning.set(true);

        // If scheduler was shut down, create a new one
        if (scheduler.isShutdown()) {
            scheduler = createScheduler();
        }

        long effectiveInterval = intervalSeconds <= 0 ? 30 : intervalSeconds;

        scheduledFuture = scheduler.scheduleAtFixedRate(() -> {
            try {
                performSync();
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (statusListener != null) {
                        statusListener.onSyncError(e.getMessage());
                    }
                });
            }
        }, 0, effectiveInterval, TimeUnit.SECONDS);
    }

    private void performSync() {
        // Fetch updates from server in background
        CompletableFuture.supplyAsync(() -> {
            // Simulate network call to fetch complaint status updates
            try {
                Thread.sleep(500); // Network delay simulation
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return fetchStatusUpdates();
        }, workerPool).thenAcceptAsync(updates -> {
            Platform.runLater(() -> {
                syncedComplaints.setAll(updates);
                DormInventoryDAO dao = new DormInventoryDAO();
                // Update any inventory changes — use dormitoryCode (not dormName)
                updates.forEach(c -> {
                    if ("RESOLVED".equals(c.getStatus())) {
                        // FIX: Use getDormitoryCode() instead of getDormName()
                        String buildingCode = c.getDormitoryCode();
                        if (buildingCode != null && !buildingCode.isEmpty()) {
                            dao.updateRoomAvailability(buildingCode, 1);
                        } else {
                            // Fallback: try to look up building code from dorm name
                            String code = dao.getBuildingNameByCode(c.getDormName());
                            if (code == null) {
                                // dormName might actually be a code — try it directly
                                dao.updateRoomAvailability(c.getDormName(), 1);
                            }
                        }
                    }
                });
                if (statusListener != null) {
                    statusListener.onSyncComplete(updates.size());
                }
            });
        }, Platform::runLater);
    }

    private List<Complaint> fetchStatusUpdates() {
        // In real implementation, call network/API
        // For now, fetch from local DB
        DormInventoryDAO dao = new DormInventoryDAO();
        return dao.getAllComplaints();
    }

    public void stopSync() {
        isRunning.set(false);
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
        }
        scheduler.shutdown();
        workerPool.shutdown();
    }

    public void setStatusListener(StatusUpdateListener listener) {
        this.statusListener = listener;
    }

    public ObservableList<Complaint> getSyncedComplaints() {
        return syncedComplaints;
    }
}
