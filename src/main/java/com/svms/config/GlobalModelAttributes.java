package com.svms.config;

import com.svms.entity.MaintenanceRecord;
import com.svms.entity.MaintenanceStatus;
import com.svms.entity.Trip;
import com.svms.entity.TripStatus;
import com.svms.entity.User;
import com.svms.entity.Vehicle;
import com.svms.entity.VehicleStatus;
import com.svms.repository.MaintenanceRepository;
import com.svms.repository.TripRepository;
import com.svms.repository.UserRepository;
import com.svms.repository.VehicleRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;
    private final MaintenanceRepository maintenanceRepository;

    public GlobalModelAttributes(UserRepository userRepository,
                                 VehicleRepository vehicleRepository,
                                 TripRepository tripRepository,
                                 MaintenanceRepository maintenanceRepository) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.tripRepository = tripRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    @ModelAttribute("activePage")
    public String activePage(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null || uri.equals("/") || uri.startsWith("/dashboard")) {
            return "dashboard";
        }
        if (uri.startsWith("/vehicles")) return "vehicles";
        if (uri.startsWith("/drivers")) return "drivers";
        if (uri.startsWith("/trips")) return "trips";
        if (uri.startsWith("/maintenance")) return "maintenance";
        if (uri.startsWith("/reports")) return "reports";
        if (uri.startsWith("/settings")) return "settings";
        return "";
    }

    @ModelAttribute("notifications")
    public List<Map<String, String>> notifications(Authentication authentication) {
        List<Map<String, String>> items = new ArrayList<>();
        if (authentication == null || !authentication.isAuthenticated()) {
            return items;
        }

        List<Vehicle> maintenanceVehicles = vehicleRepository.searchVehicles(null, VehicleStatus.MAINTENANCE);
        for (Vehicle v : maintenanceVehicles) {
            items.add(Map.of(
                    "type", "warning",
                    "title", v.getVehicleNumber() + " in Maintenance",
                    "detail", v.getVehicleName() + " requires service attention",
                    "link", "/maintenance"
            ));
        }

        List<MaintenanceRecord> scheduled = maintenanceRepository.searchMaintenance(null, MaintenanceStatus.SCHEDULED);
        for (MaintenanceRecord m : scheduled) {
            if (items.size() >= 6) break;
            items.add(Map.of(
                    "type", "info",
                    "title", "Scheduled: " + m.getVehicle().getVehicleNumber(),
                    "detail", m.getDescription() + " (" + m.getMaintenanceDate() + ")",
                    "link", "/maintenance"
            ));
        }

        List<Trip> ongoing = tripRepository.searchTrips(null, TripStatus.ONGOING);
        for (Trip t : ongoing) {
            if (items.size() >= 8) break;
            items.add(Map.of(
                    "type", "primary",
                    "title", "Active Trip: " + t.getVehicle().getVehicleNumber(),
                    "detail", t.getStartLocation() + " \u2192 " + t.getDestination(),
                    "link", "/trips"
            ));
        }

        return items;
    }
}
