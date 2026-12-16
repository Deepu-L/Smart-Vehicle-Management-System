package com.svms.controller;

import com.svms.service.DriverService;
import com.svms.service.MaintenanceService;
import com.svms.service.TripService;
import com.svms.service.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchController {

    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final TripService tripService;
    private final MaintenanceService maintenanceService;

    public SearchController(VehicleService vehicleService,
                            DriverService driverService,
                            TripService tripService,
                            MaintenanceService maintenanceService) {
        this.vehicleService = vehicleService;
        this.driverService = driverService;
        this.tripService = tripService;
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/search")
    public String globalSearch(@RequestParam(required = false, defaultValue = "") String q, Model model) {
        String query = q != null ? q.trim() : "";
        if (query.isEmpty()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("pageTitle", "Search Results");
        model.addAttribute("query", query);
        model.addAttribute("vehicles", vehicleService.search(query, null));
        model.addAttribute("drivers", driverService.search(query));
        model.addAttribute("trips", tripService.search(query, null));
        model.addAttribute("maintenanceRecords", maintenanceService.search(query, null));

        return "search";
    }
}
