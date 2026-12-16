package com.svms.repository;

import com.svms.entity.MaintenanceRecord;
import com.svms.entity.MaintenanceStatus;
import com.svms.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, Long> {

    long countByStatus(MaintenanceStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, MaintenanceStatus status);

    long countByVehicleAndStatusAndIdNot(Vehicle vehicle, MaintenanceStatus status, Long id);

    void deleteByVehicle(Vehicle vehicle);

    List<MaintenanceRecord> findTop5ByOrderByMaintenanceDateDescIdDesc();

    List<MaintenanceRecord> findTop5ByVehicleOrderByMaintenanceDateDescIdDesc(Vehicle vehicle);

    long countByVehicle(Vehicle vehicle);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.vehicle = :vehicle")
    BigDecimal getMaintenanceCostByVehicle(@Param("vehicle") Vehicle vehicle);

    List<MaintenanceRecord> findAllByOrderByMaintenanceDateDescIdDesc();

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m")
    BigDecimal getTotalMaintenanceCost();

    @Query("SELECT m.vehicle.id, COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m GROUP BY m.vehicle.id")
    List<Object[]> sumCostPerVehicle();

    @Query("SELECT m FROM MaintenanceRecord m JOIN m.vehicle v WHERE " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(v.vehicleNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.vehicleName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY m.maintenanceDate DESC, m.id DESC")
    List<MaintenanceRecord> searchMaintenance(@Param("keyword") String keyword,
                                              @Param("status") MaintenanceStatus status);
}
