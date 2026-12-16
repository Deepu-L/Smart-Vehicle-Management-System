package com.svms.entity;

public enum VehicleStatus {
    AVAILABLE("Available"),
    IN_USE("In Use"),
    MAINTENANCE("Maintenance");

    private final String displayName;

    VehicleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
