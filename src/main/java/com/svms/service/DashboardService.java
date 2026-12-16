package com.svms.service;

import com.svms.dto.VehicleUsageStat;
import com.svms.entity.MaintenanceRecord;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final MaintenanceRepository maintenanceRepository;

    public DashboardService(VehicleRepository vehicleRepository,
                            DriverRepository driverRepository,
                            TripRepository tripRepository,
                            MaintenanceRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAllByOrderByIdDesc();
    }

    public long getTotalVehicles() {
        return vehicleRepository.count();
    }

    public long getAvailableVehicles() {
        return vehicleRepository.countByStatus(VehicleStatus.AVAILABLE);
    }

    public long getInUseVehicles() {
        return vehicleRepository.countByStatus(VehicleStatus.IN_USE);
    }

    public long getMaintenanceVehicles() {
        return vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE);
    }

    public long getTotalDrivers() {
        return driverRepository.count();
    }

    public long getTotalTrips() {
        return tripRepository.count();
    }

    public long getPendingTrips() {
        return tripRepository.countByStatus(TripStatus.PENDING);
    }

    public long getOngoingTrips() {
        return tripRepository.countByStatus(TripStatus.ONGOING);
    }

    public long getCompletedTrips() {
        return tripRepository.countByStatus(TripStatus.COMPLETED);
    }

    public long getTotalMaintenanceRecords() {
        return maintenanceRepository.count();
    }

    public long getScheduledMaintenance() {
        return maintenanceRepository.countByStatus(MaintenanceStatus.SCHEDULED);
    }

    public long getInProgressMaintenance() {
        return maintenanceRepository.countByStatus(MaintenanceStatus.IN_PROGRESS);
    }

    public long getCompletedMaintenance() {
        return maintenanceRepository.countByStatus(MaintenanceStatus.COMPLETED);
    }

    public BigDecimal getTotalMaintenanceCost() {
        BigDecimal total = maintenanceRepository.getTotalMaintenanceCost();
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Trip> getRecentTrips() {
        return tripRepository.findTop5ByOrderByTripDateDescIdDesc();
    }

    public List<MaintenanceRecord> getRecentMaintenance() {
        return maintenanceRepository.findTop5ByOrderByMaintenanceDateDescIdDesc();
    }

    public Map<String, Long> getVehicleTypeDistribution() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (Vehicle v : vehicles) {
            distribution.merge(v.getVehicleType(), 1L, Long::sum);
        }
        return distribution;
    }

    public Map<String, Long> getFuelTypeDistribution() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (Vehicle v : vehicles) {
            distribution.merge(v.getFuelType(), 1L, Long::sum);
        }
        return distribution;
    }

    public List<VehicleUsageStat> getVehicleUsageStats() {
        List<Vehicle> vehicles = vehicleRepository.findAllByOrderByIdDesc();
        List<Trip> allTrips = tripRepository.findAll();
        List<MaintenanceRecord> allMaintenance = maintenanceRepository.findAll();

        Map<Long, Long> totalTripsMap = new LinkedHashMap<>();
        Map<Long, Long> completedTripsMap = new LinkedHashMap<>();
        for (Trip trip : allTrips) {
            Long vId = trip.getVehicle().getId();
            totalTripsMap.merge(vId, 1L, Long::sum);
            if (trip.getStatus() == TripStatus.COMPLETED) {
                completedTripsMap.merge(vId, 1L, Long::sum);
            }
        }

        Map<Long, Long> maintCountMap = new LinkedHashMap<>();
        Map<Long, BigDecimal> maintCostMap = new LinkedHashMap<>();
        for (MaintenanceRecord record : allMaintenance) {
            Long vId = record.getVehicle().getId();
            maintCountMap.merge(vId, 1L, Long::sum);
            maintCostMap.merge(vId, record.getCost(), BigDecimal::add);
        }

        List<VehicleUsageStat> stats = new ArrayList<>();
        for (Vehicle v : vehicles) {
            stats.add(new VehicleUsageStat(
                    v,
                    totalTripsMap.getOrDefault(v.getId(), 0L),
                    completedTripsMap.getOrDefault(v.getId(), 0L),
                    maintCountMap.getOrDefault(v.getId(), 0L),
                    maintCostMap.getOrDefault(v.getId(), BigDecimal.ZERO)
            ));
        }
        return stats;
    }
}
