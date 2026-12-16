package com.svms.repository;

import com.svms.entity.Driver;
import com.svms.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    boolean existsByLicenceNumberIgnoreCase(String licenceNumber);

    boolean existsByLicenceNumberIgnoreCaseAndIdNot(String licenceNumber, Long id);

    List<Driver> findByAssignedVehicle(Vehicle vehicle);

    List<Driver> findAllByOrderByIdDesc();

    @Query("SELECT d FROM Driver d LEFT JOIN d.assignedVehicle v WHERE " +
           "(:assigned IS NULL OR :assigned = '' OR " +
           "(:assigned = 'ASSIGNED' AND d.assignedVehicle IS NOT NULL) OR " +
           "(:assigned = 'UNASSIGNED' AND d.assignedVehicle IS NULL)) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(d.driverName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.contactNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.licenceNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(v.vehicleNumber, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(v.vehicleName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY d.id DESC")
    List<Driver> searchDrivers(@Param("keyword") String keyword, @Param("assigned") String assigned);
}
