package com.svms.entity;

public enum TripStatus {
    PENDING("Pending"),
    ONGOING("Ongoing"),
    COMPLETED("Completed");

    private final String displayName;

    TripStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
