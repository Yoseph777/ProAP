package edu.university.compass.multithreading;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.models.Complaint;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class BackgroundSyncService {
    private final ScheduledExecutorService scheduler;
    private final ExecutorService workerPool;
    private final AtomicBoolean isRunning;
    private final ObservableList<Complaint> syncedComplaints;

    private StatusUpdateListener statusListener;

    public interface StatusUpdateListener {
        void onSyncComplete(int updatedCount);
        void onSyncError(String error);
    }

    public BackgroundSyncService() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "COMPASS-Sync");
            t.setDaemon(true);
            return t;
        });
        this.workerPool = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "COMPASS-Worker");
            t.setDaemon(true);
            return t;
        });
        this.isRunning = new AtomicBoolean(false);
        this.syncedComplaints = FXCollections.observableArrayList();
    }

    public void startPeriodicSync(long intervalSeconds) {
        if (isRunning.get()) return;
        isRunning.set(true);

        scheduler.scheduleAtFixedRate(() -> {
            try {
                performSync();
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (statusListener != null) {
                        statusListener.onSyncError(e.getMessage());
                    }
                });
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);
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
                // Update any inventory changes
                updates.forEach(c -> {
                    if ("RESOLVED".equals(c.getStatus())) {
                        dao.updateRoomAvailability(c.getDormName(), 1);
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
        return List.of();
    }

    public void stopSync() {
        isRunning.set(false);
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