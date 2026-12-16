package com.svms.service;

import com.svms.entity.Driver;
import com.svms.entity.Vehicle;
import com.svms.repository.DriverRepository;
import com.svms.repository.TripRepository;
import com.svms.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;

    public DriverService(DriverRepository driverRepository,
                         VehicleRepository vehicleRepository,
                         TripRepository tripRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.tripRepository = tripRepository;
    }

    public List<Driver> findAll() {
        return driverRepository.findAllByOrderByIdDesc();
    }

    public List<Driver> search(String keyword) {
        return search(keyword, null);
    }

    public List<Driver> search(String keyword, String assignedFilter) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String cleanAssigned = (assignedFilter != null && !assignedFilter.isBlank())
                ? assignedFilter.trim().toUpperCase()
                : null;
        return driverRepository.searchDrivers(cleanKeyword, cleanAssigned);
    }

    public Driver findById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found with ID: " + id));
    }

    @Transactional
    public Driver save(Driver driver, Long vehicleId) {
        String normalizedLicence = driver.getLicenceNumber().trim().toUpperCase();
        driver.setLicenceNumber(normalizedLicence);

        Vehicle assignedVehicle = null;
        if (vehicleId != null) {
            assignedVehicle = vehicleRepository.findById(vehicleId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected vehicle does not exist."));
        }

        if (driver.getId() == null) {
            if (driverRepository.existsByLicenceNumberIgnoreCase(normalizedLicence)) {
                throw new IllegalArgumentException("A driver with licence number '" + normalizedLicence + "' already exists.");
            }
            driver.setAssignedVehicle(assignedVehicle);
            return driverRepository.save(driver);
        } else {
            if (driverRepository.existsByLicenceNumberIgnoreCaseAndIdNot(normalizedLicence, driver.getId())) {
                throw new IllegalArgumentException("Another driver with licence number '" + normalizedLicence + "' already exists.");
            }
            Driver existing = findById(driver.getId());
            existing.setDriverName(driver.getDriverName().trim());
            existing.setContactNumber(driver.getContactNumber().trim());
            existing.setLicenceNumber(normalizedLicence);
            existing.setAssignedVehicle(assignedVehicle);
            return driverRepository.save(existing);
        }
    }

    @Transactional
    public void delete(Long id) {
        Driver driver = findById(id);
        tripRepository.deleteByDriver(driver);
        driverRepository.delete(driver);
    }

    public long countTotal() {
        return driverRepository.count();
    }
}
