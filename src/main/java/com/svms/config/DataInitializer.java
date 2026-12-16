package com.svms.config;

import com.svms.entity.*;
import com.svms.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           VehicleRepository vehicleRepository,
                           DriverRepository driverRepository,
                           TripRepository tripRepository,
                           MaintenanceRepository maintenanceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedFleetData();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            User admin = new User(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "Arjun Mehta",
                    "arjun.mehta@fleetpulse.io",
                    "ADMIN"
            );
            User manager = new User(
                    "manager",
                    passwordEncoder.encode("manager123"),
                    "Priya Nair",
                    "priya.nair@fleetpulse.io",
                    "MANAGER"
            );
            userRepository.saveAll(List.of(admin, manager));
            log.info("Seeded default users (admin / manager).");
        }
    }

    private void seedFleetData() {
        if (vehicleRepository.count() > 0) {
            return;
        }

        Vehicle v1 = new Vehicle("KA-01-MH-2041", "Toyota Innova Hycross", "SUV", "2024 ZX Hybrid", "Hybrid", LocalDate.now().minusMonths(10), VehicleStatus.IN_USE);
        Vehicle v2 = new Vehicle("KA-05-TR-8812", "Tata Ace Gold", "Truck", "2023 CX Plus", "Diesel", LocalDate.now().minusMonths(16), VehicleStatus.AVAILABLE);
        Vehicle v3 = new Vehicle("MH-12-EV-4590", "Tata Nexon EV", "Electric", "2024 Empowered LR", "Electric", LocalDate.now().minusMonths(5), VehicleStatus.AVAILABLE);
        Vehicle v4 = new Vehicle("DL-03-SD-7721", "Honda City e:HEV", "Sedan", "2023 ZX CVT", "Hybrid", LocalDate.now().minusMonths(14), VehicleStatus.IN_USE);
        Vehicle v5 = new Vehicle("KA-03-VN-3109", "Force Traveller", "Van", "2022 3350 Super", "Diesel", LocalDate.now().minusMonths(26), VehicleStatus.MAINTENANCE);
        Vehicle v6 = new Vehicle("TN-09-BS-5540", "Ashok Leyland Oyster", "Bus", "2022 Staff Shuttle", "Diesel", LocalDate.now().minusMonths(22), VehicleStatus.AVAILABLE);
        Vehicle v7 = new Vehicle("KA-02-SD-9014", "Hyundai Verna", "Sedan", "2024 SX Turbo", "Petrol", LocalDate.now().minusMonths(7), VehicleStatus.AVAILABLE);
        Vehicle v8 = new Vehicle("MH-04-TR-6433", "Mahindra Bolero Pik-Up", "Truck", "2023 ExtraLong FB", "Diesel", LocalDate.now().minusMonths(19), VehicleStatus.MAINTENANCE);

        List<Vehicle> savedVehicles = vehicleRepository.saveAll(List.of(v1, v2, v3, v4, v5, v6, v7, v8));
        v1 = savedVehicles.get(0);
        v2 = savedVehicles.get(1);
        v3 = savedVehicles.get(2);
        v4 = savedVehicles.get(3);
        v5 = savedVehicles.get(4);
        v6 = savedVehicles.get(5);
        v7 = savedVehicles.get(6);
        v8 = savedVehicles.get(7);

        Driver d1 = new Driver("Rajesh Kumar", "+91 98450 11234", "KA0120180045123", v1);
        Driver d2 = new Driver("Suresh Babu", "+91 98801 44567", "KA0520190078234", v2);
        Driver d3 = new Driver("Vikram Deshmukh", "+91 97654 22890", "MH1220200033411", v3);
        Driver d4 = new Driver("Anil Sharma", "+91 98112 77345", "DL0320170091205", v4);
        Driver d5 = new Driver("Karthik Subramanian", "+91 94440 88912", "TN0920160065432", v6);
        Driver d6 = new Driver("Manoj Patel", "+91 99250 33678", "KA0220210019874", v7);

        List<Driver> savedDrivers = driverRepository.saveAll(List.of(d1, d2, d3, d4, d5, d6));
        d1 = savedDrivers.get(0);
        d2 = savedDrivers.get(1);
        d3 = savedDrivers.get(2);
        d4 = savedDrivers.get(3);
        d5 = savedDrivers.get(4);
        d6 = savedDrivers.get(5);

        Trip t1 = new Trip(v1, d1, "Bengaluru Tech Park", "Mysuru Corporate Hub", LocalDate.now(), TripStatus.ONGOING, "Executive client visit");
        Trip t2 = new Trip(v4, d4, "Gurugram HQ", "Noida Logistics Center", LocalDate.now(), TripStatus.ONGOING, "Daily inter-office shuttle");
        Trip t3 = new Trip(v3, d3, "Pune Hinjewadi", "Mumbai BKC", LocalDate.now().plusDays(1), TripStatus.PENDING, "Scheduled EV transfer");
        Trip t4 = new Trip(v2, d2, "Whitefield Warehouse", "Hosur Industrial Park", LocalDate.now().plusDays(2), TripStatus.PENDING, "Equipment delivery");
        Trip t5 = new Trip(v6, d5, "Chennai Guindy", "Sriperumbudur Plant", LocalDate.now().minusDays(2), TripStatus.COMPLETED, "Morning shift staff shuttle");
        Trip t6 = new Trip(v7, d6, "Indiranagar Office", "Kempegowda Airport", LocalDate.now().minusDays(4), TripStatus.COMPLETED, "Airport pickup");
        Trip t7 = new Trip(v1, d1, "Electronic City", "Tumakuru Industrial Zone", LocalDate.now().minusDays(7), TripStatus.COMPLETED, "Site inspection");
        Trip t8 = new Trip(v3, d3, "Pune Airport", "Chakan Auto Hub", LocalDate.now().minusDays(10), TripStatus.COMPLETED, "Vendor audit");
        tripRepository.saveAll(List.of(t1, t2, t3, t4, t5, t6, t7, t8));

        MaintenanceRecord m1 = new MaintenanceRecord(v5, LocalDate.now(), "Brake pad replacement and suspension alignment", new BigDecimal("8450.00"), MaintenanceStatus.IN_PROGRESS);
        MaintenanceRecord m2 = new MaintenanceRecord(v8, LocalDate.now().minusDays(1), "Engine oil change, clutch plate inspection & coolant flush", new BigDecimal("11200.00"), MaintenanceStatus.IN_PROGRESS);
        MaintenanceRecord m3 = new MaintenanceRecord(v2, LocalDate.now().plusDays(4), "Scheduled 20,000 km periodic service", new BigDecimal("4800.00"), MaintenanceStatus.SCHEDULED);
        MaintenanceRecord m4 = new MaintenanceRecord(v6, LocalDate.now().plusDays(7), "AC compressor belt check and cabin filter change", new BigDecimal("6500.00"), MaintenanceStatus.SCHEDULED);
        MaintenanceRecord m5 = new MaintenanceRecord(v1, LocalDate.now().minusDays(15), "Hybrid battery diagnostics and wheel balancing", new BigDecimal("5200.00"), MaintenanceStatus.COMPLETED);
        MaintenanceRecord m6 = new MaintenanceRecord(v4, LocalDate.now().minusDays(25), "Periodic tire rotation and wiper blade replacement", new BigDecimal("3600.00"), MaintenanceStatus.COMPLETED);
        maintenanceRepository.saveAll(List.of(m1, m2, m3, m4, m5, m6));

        log.info("Seeded sample vehicles, drivers, trips, and maintenance records.");
    }
}
