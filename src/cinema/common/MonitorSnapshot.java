package cinema.common;

import java.io.Serializable;
import java.util.List;

public class MonitorSnapshot implements Serializable {
    private final int showtimeCount;
    private final int orderCount;
    private final int activeLockCount;
    private final List<String> schedulerHistory;
    private final List<String> recentOrders;
    private final String replicaDirectory;
    private final String lastReplicationMessage;

    public MonitorSnapshot(
            int showtimeCount,
            int orderCount,
            int activeLockCount,
            List<String> schedulerHistory,
            List<String> recentOrders,
            String replicaDirectory,
            String lastReplicationMessage) {
        this.showtimeCount = showtimeCount;
        this.orderCount = orderCount;
        this.activeLockCount = activeLockCount;
        this.schedulerHistory = List.copyOf(schedulerHistory);
        this.recentOrders = List.copyOf(recentOrders);
        this.replicaDirectory = replicaDirectory;
        this.lastReplicationMessage = lastReplicationMessage;
    }

    public int getShowtimeCount() {
        return showtimeCount;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public int getActiveLockCount() {
        return activeLockCount;
    }

    public List<String> getSchedulerHistory() {
        return schedulerHistory;
    }

    public List<String> getRecentOrders() {
        return recentOrders;
    }

    public String getReplicaDirectory() {
        return replicaDirectory;
    }

    public String getLastReplicationMessage() {
        return lastReplicationMessage;
    }
}

