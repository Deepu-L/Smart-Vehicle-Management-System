package com.svms.service;

import com.svms.entity.MaintenanceRecord;
import com.svms.entity.MaintenanceStatus;
import com.svms.entity.TripStatus;
import com.svms.entity.Vehicle;
import com.svms.entity.VehicleStatus;
import com.svms.repository.MaintenanceRepository;
import com.svms.repository.TripRepository;
import com.svms.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;

    public MaintenanceService(MaintenanceRepository maintenanceRepository,
                              VehicleRepository vehicleRepository,
                              TripRepository tripRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.tripRepository = tripRepository;
    }

    public List<MaintenanceRecord> findAll() {
        return maintenanceRepository.findAllByOrderByMaintenanceDateDescIdDesc();
    }

    public List<MaintenanceRecord> findRecentRecords() {
        return maintenanceRepository.findTop5ByOrderByMaintenanceDateDescIdDesc();
    }

    public List<MaintenanceRecord> search(String keyword, MaintenanceStatus status) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return maintenanceRepository.searchMaintenance(cleanKeyword, status);
    }

    public MaintenanceRecord findById(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Maintenance record not found with ID: " + id));
    }

    @Transactional
    public MaintenanceRecord save(MaintenanceRecord record, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid vehicle."));

        MaintenanceRecord saved;
        if (record.getId() == null) {
            record.setVehicle(vehicle);
            record.setDescription(record.getDescription().trim());
            saved = maintenanceRepository.save(record);
        } else {
            MaintenanceRecord existing = findById(record.getId());
            Vehicle previousVehicle = existing.getVehicle();
            existing.setVehicle(vehicle);
            existing.setMaintenanceDate(record.getMaintenanceDate());
            existing.setDescription(record.getDescription().trim());
            existing.setCost(record.getCost());
            existing.setStatus(record.getStatus());
            saved = maintenanceRepository.save(existing);

            if (!previousVehicle.getId().equals(vehicle.getId())) {
                syncVehicleStatus(previousVehicle);
            }
        }

        syncVehicleStatus(vehicle);
        return saved;
    }

    @Transactional
    public void updateStatus(Long id, MaintenanceStatus newStatus) {
        MaintenanceRecord record = findById(id);
        record.setStatus(newStatus);
        maintenanceRepository.save(record);
        syncVehicleStatus(record.getVehicle());
    }

    @Transactional
    public void delete(Long id) {
        MaintenanceRecord record = findById(id);
        Vehicle vehicle = record.getVehicle();
        maintenanceRepository.delete(record);
        syncVehicleStatus(vehicle);
    }

    private void syncVehicleStatus(Vehicle vehicle) {
        boolean hasInProgress =
                maintenanceRepository.countByVehicleAndStatus(vehicle, MaintenanceStatus.IN_PROGRESS) > 0;
        if (hasInProgress) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle);
            return;
        }

        boolean hasOngoingTrip = tripRepository.countByVehicleAndStatus(vehicle, TripStatus.ONGOING) > 0;
        if (hasOngoingTrip) {
            vehicle.setStatus(VehicleStatus.IN_USE);
            vehicleRepository.save(vehicle);
        } else if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }
    }

    public BigDecimal getTotalCost() {
        BigDecimal total = maintenanceRepository.getTotalMaintenanceCost();
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalCostByVehicle(Vehicle vehicle) {
        BigDecimal total = maintenanceRepository.getMaintenanceCostByVehicle(vehicle);
        return total != null ? total : BigDecimal.ZERO;
    }

    public long countByVehicle(Vehicle vehicle) {
        return maintenanceRepository.countByVehicle(vehicle);
    }

    public long countTotal() {
        return maintenanceRepository.count();
    }

    public long countByStatus(MaintenanceStatus status) {
        return maintenanceRepository.countByStatus(status);
    }
}
