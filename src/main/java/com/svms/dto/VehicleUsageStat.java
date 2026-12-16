package com.svms.dto;

import com.svms.entity.Vehicle;

import java.math.BigDecimal;

public class VehicleUsageStat {

    private final Vehicle vehicle;
    private final long totalTrips;
    private final long completedTrips;
    private final long maintenanceCount;
    private final BigDecimal maintenanceCost;

    public VehicleUsageStat(Vehicle vehicle, long totalTrips, long completedTrips,
                            long maintenanceCount, BigDecimal maintenanceCost) {
        this.vehicle = vehicle;
        this.totalTrips = totalTrips;
        this.completedTrips = completedTrips;
        this.maintenanceCount = maintenanceCount;
        this.maintenanceCost = maintenanceCost;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public long getTotalTrips() {
        return totalTrips;
    }

    public long getCompletedTrips() {
        return completedTrips;
    }

    public long getMaintenanceCount() {
        return maintenanceCount;
    }

    public BigDecimal getMaintenanceCost() {
        return maintenanceCost;
    }
}
