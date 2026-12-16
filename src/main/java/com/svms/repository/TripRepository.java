package com.svms.repository;

import com.svms.entity.Driver;
import com.svms.entity.Trip;
import com.svms.entity.TripStatus;
import com.svms.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    long countByStatus(TripStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, TripStatus status);

    long countByVehicleAndStatusAndIdNot(Vehicle vehicle, TripStatus status, Long id);

    void deleteByVehicle(Vehicle vehicle);

    void deleteByDriver(Driver driver);

    List<Trip> findTop5ByOrderByTripDateDescIdDesc();

    List<Trip> findTop5ByVehicleOrderByTripDateDescIdDesc(Vehicle vehicle);

    List<Trip> findTop5ByDriverOrderByTripDateDescIdDesc(Driver driver);

    long countByVehicle(Vehicle vehicle);

    long countByDriver(Driver driver);

    List<Trip> findAllByOrderByTripDateDescIdDesc();

    @Query("SELECT t FROM Trip t JOIN t.vehicle v JOIN t.driver d WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(v.vehicleNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.vehicleName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.driverName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.startLocation) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.destination) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY t.tripDate DESC, t.id DESC")
    List<Trip> searchTrips(@Param("keyword") String keyword, @Param("status") TripStatus status);

    @Query("SELECT t.vehicle.id, COUNT(t) FROM Trip t GROUP BY t.vehicle.id")
    List<Object[]> countTripsPerVehicle();

    @Query("SELECT t.vehicle.id, COUNT(t) FROM Trip t WHERE t.status = com.svms.entity.TripStatus.COMPLETED GROUP BY t.vehicle.id")
    List<Object[]> countCompletedTripsPerVehicle();
}
