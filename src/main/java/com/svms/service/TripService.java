package com.svms.service;

import com.svms.entity.Driver;
import com.svms.entity.MaintenanceStatus;
import com.svms.entity.Trip;
import com.svms.entity.TripStatus;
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
public class TripService {

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final MaintenanceRepository maintenanceRepository;

    public TripService(TripRepository tripRepository,
                       VehicleRepository vehicleRepository,
                       DriverRepository driverRepository,
                       MaintenanceRepository maintenanceRepository) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public List<Trip> findAll() {
        return tripRepository.findAllByOrderByTripDateDescIdDesc();
    }

    public List<Trip> findRecentTrips() {
        return tripRepository.findTop5ByOrderByTripDateDescIdDesc();
    }

    public List<Trip> search(String keyword, TripStatus status) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return tripRepository.searchTrips(cleanKeyword, status);
    }

    public Trip findById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with ID: " + id));
    }

    @Transactional
    public Trip save(Trip trip, Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid vehicle."));
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid driver."));

        if (trip.getStatus() == TripStatus.ONGOING && vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new IllegalArgumentException("Vehicle " + vehicle.getVehicleNumber() +
                    " is currently under maintenance and cannot be assigned an ongoing trip.");
        }

        Trip saved;
        if (trip.getId() == null) {
            trip.setVehicle(vehicle);
            trip.setDriver(driver);
            trip.setStartLocation(trip.getStartLocation().trim());
            trip.setDestination(trip.getDestination().trim());
            saved = tripRepository.save(trip);
        } else {
            Trip existing = findById(trip.getId());
            Vehicle previousVehicle = existing.getVehicle();
            existing.setVehicle(vehicle);
            existing.setDriver(driver);
            existing.setStartLocation(trip.getStartLocation().trim());
            existing.setDestination(trip.getDestination().trim());
            existing.setTripDate(trip.getTripDate());
            existing.setStatus(trip.getStatus());
            existing.setNotes(trip.getNotes() != null ? trip.getNotes().trim() : null);
            saved = tripRepository.save(existing);

            if (!previousVehicle.getId().equals(vehicle.getId())) {
                syncVehicleStatus(previousVehicle);
            }
        }

        syncVehicleStatus(vehicle);
        return saved;
    }

    @Transactional
    public void updateStatus(Long id, TripStatus newStatus) {
        Trip trip = findById(id);
        Vehicle vehicle = trip.getVehicle();

        if (newStatus == TripStatus.ONGOING && vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new IllegalArgumentException("Vehicle " + vehicle.getVehicleNumber() +
                    " is currently in maintenance. Complete maintenance before starting the trip.");
        }

        trip.setStatus(newStatus);
        tripRepository.save(trip);
        syncVehicleStatus(vehicle);
    }

    @Transactional
    public void delete(Long id) {
        Trip trip = findById(id);
        Vehicle vehicle = trip.getVehicle();
        tripRepository.delete(trip);
        syncVehicleStatus(vehicle);
    }

    private void syncVehicleStatus(Vehicle vehicle) {
        boolean hasInProgressMaintenance =
                maintenanceRepository.countByVehicleAndStatus(vehicle, MaintenanceStatus.IN_PROGRESS) > 0;
        if (hasInProgressMaintenance) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle);
            return;
        }

        boolean hasOngoingTrip = tripRepository.countByVehicleAndStatus(vehicle, TripStatus.ONGOING) > 0;
        if (hasOngoingTrip) {
            vehicle.setStatus(VehicleStatus.IN_USE);
            vehicleRepository.save(vehicle);
        } else if (vehicle.getStatus() == VehicleStatus.IN_USE) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }
    }

    public long countByStatus(TripStatus status) {
        return tripRepository.countByStatus(status);
    }

    public long countTotal() {
        return tripRepository.count();
    }
}
