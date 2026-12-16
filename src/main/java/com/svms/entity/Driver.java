package com.svms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Driver name is required")
    @Size(max = 100, message = "Driver name must not exceed 100 characters")
    @Column(name = "driver_name", nullable = false, length = 100)
    private String driverName;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "Enter a valid contact number (7-20 digits)")
    @Column(name = "contact_number", nullable = false, length = 20)
    private String contactNumber;

    @NotBlank(message = "Driving licence number is required")
    @Size(max = 40, message = "Licence number must not exceed 40 characters")
    @Column(name = "licence_number", nullable = false, unique = true, length = 40)
    private String licenceNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_vehicle_id")
    private Vehicle assignedVehicle;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Driver() {
    }

    public Driver(String driverName, String contactNumber, String licenceNumber, Vehicle assignedVehicle) {
        this.driverName = driverName;
        this.contactNumber = contactNumber;
        this.licenceNumber = licenceNumber;
        this.assignedVehicle = assignedVehicle;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        normalizeLicence();
    }

    @PreUpdate
    protected void onUpdate() {
        normalizeLicence();
    }

    private void normalizeLicence() {
        if (this.licenceNumber != null) {
            this.licenceNumber = this.licenceNumber.trim().toUpperCase();
        }
    }

    public String getFormattedId() {
        return id != null ? String.format("DR-%03d", id) : "DR-NEW";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public Vehicle getAssignedVehicle() {
        return assignedVehicle;
    }

    public void setAssignedVehicle(Vehicle assignedVehicle) {
        this.assignedVehicle = assignedVehicle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
