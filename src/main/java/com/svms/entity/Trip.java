package com.svms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Please select a vehicle")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @NotNull(message = "Please select a driver")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @NotBlank(message = "Starting location is required")
    @Size(max = 120, message = "Starting location must not exceed 120 characters")
    @Column(name = "start_location", nullable = false, length = 120)
    private String startLocation;

    @NotBlank(message = "Destination is required")
    @Size(max = 120, message = "Destination must not exceed 120 characters")
    @Column(nullable = false, length = 120)
    private String destination;

    @NotNull(message = "Trip date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "trip_date", nullable = false)
    private LocalDate tripDate;

    @NotNull(message = "Trip status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripStatus status = TripStatus.PENDING;

    @Size(max = 255, message = "Notes must not exceed 255 characters")
    @Column(length = 255)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Trip() {
    }

    public Trip(Vehicle vehicle, Driver driver, String startLocation, String destination,
                LocalDate tripDate, TripStatus status, String notes) {
        this.vehicle = vehicle;
        this.driver = driver;
        this.startLocation = startLocation;
        this.destination = destination;
        this.tripDate = tripDate;
        this.status = status;
        this.notes = notes;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public String getFormattedId() {
        return id != null ? String.format("TR-%03d", id) : "TR-NEW";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getTripDate() {
        return tripDate;
    }

    public void setTripDate(LocalDate tripDate) {
        this.tripDate = tripDate;
    }

    public TripStatus getStatus() {
        return status;
    }

    public void setStatus(TripStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
