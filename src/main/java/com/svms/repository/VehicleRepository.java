package com.svms.repository;

import com.svms.entity.Vehicle;
import com.svms.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVehicleNumberIgnoreCase(String vehicleNumber);

    boolean existsByVehicleNumberIgnoreCaseAndIdNot(String vehicleNumber, Long id);

    boolean existsByVehicleNumberIgnoreCase(String vehicleNumber);

    long countByStatus(VehicleStatus status);

    List<Vehicle> findAllByOrderByIdDesc();

    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(v.vehicleNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.vehicleName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.vehicleType) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.fuelType) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY v.id DESC")
    List<Vehicle> searchVehicles(@Param("keyword") String keyword, @Param("status") VehicleStatus status);
}
