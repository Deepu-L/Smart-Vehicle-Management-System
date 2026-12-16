package com.svms.service;

import com.svms.entity.Driver;
import com.svms.entity.Vehicle;
import com.svms.entity.VehicleStatus;
import com.svms.repository.DriverRepository;
import com.svms.repository.MaintenanceRepository;
import com.svms.repository.TripRepository;
import com.svms.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final MaintenanceRepository maintenanceRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          DriverRepository driverRepository,
                          TripRepository tripRepository,
                          MaintenanceRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAllByOrderByIdDesc();
    }

    public List<Vehicle> search(String keyword, VehicleStatus status) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return vehicleRepository.searchVehicles(cleanKeyword, status);
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found with ID: " + id));
    }

    @Transactional
    public Vehicle save(Vehicle vehicle) {
        String normalizedNumber = vehicle.getVehicleNumber().trim().toUpperCase();
        vehicle.setVehicleNumber(normalizedNumber);

        if (vehicle.getId() == null) {
            if (vehicleRepository.existsByVehicleNumberIgnoreCase(normalizedNumber)) {
                throw new IllegalArgumentException("A vehicle with number '" + normalizedNumber + "' already exists.");
            }
            return vehicleRepository.save(vehicle);
        } else {
            if (vehicleRepository.existsByVehicleNumberIgnoreCaseAndIdNot(normalizedNumber, vehicle.getId())) {
                throw new IllegalArgumentException("Another vehicle with number '" + normalizedNumber + "' already exists.");
            }
            Vehicle existing = findById(vehicle.getId());
            existing.setVehicleNumber(normalizedNumber);
            existing.setVehicleName(vehicle.getVehicleName().trim());
            existing.setVehicleType(vehicle.getVehicleType().trim());
            existing.setModel(vehicle.getModel().trim());
            existing.setFuelType(vehicle.getFuelType().trim());
            existing.setRegistrationDate(vehicle.getRegistrationDate());
            existing.setStatus(vehicle.getStatus());
            return vehicleRepository.save(existing);
        }
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = findById(id);

        List<Driver> assignedDrivers = driverRepository.findByAssignedVehicle(vehicle);
        for (Driver driver : assignedDrivers) {
            driver.setAssignedVehicle(null);
            driverRepository.save(driver);
        }

        tripRepository.deleteByVehicle(vehicle);
        maintenanceRepository.deleteByVehicle(vehicle);
        vehicleRepository.delete(vehicle);
    }

    public long countTotal() {
        return vehicleRepository.count();
    }

    public long countByStatus(VehicleStatus status) {
        return vehicleRepository.countByStatus(status);
    }
}
