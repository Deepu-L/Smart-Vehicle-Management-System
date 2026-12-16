package com.svms.controller;

import com.svms.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.Map;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalVehicles = dashboardService.getTotalVehicles();
        long availableVehicles = dashboardService.getAvailableVehicles();
        long inUseVehicles = dashboardService.getInUseVehicles();
        long maintenanceVehicles = dashboardService.getMaintenanceVehicles();

        long availablePct = totalVehicles > 0 ? Math.round((availableVehicles * 100.0) / totalVehicles) : 0;
        long inUsePct = totalVehicles > 0 ? Math.round((inUseVehicles * 100.0) / totalVehicles) : 0;
        long maintenancePct = totalVehicles > 0 ? Math.round((maintenanceVehicles * 100.0) / totalVehicles) : 0;

        Map<String, Long> typeDistribution = dashboardService.getVehicleTypeDistribution();

        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("totalVehicles", totalVehicles);
        model.addAttribute("availableVehicles", availableVehicles);
        model.addAttribute("inUseVehicles", inUseVehicles);
        model.addAttribute("maintenanceVehicles", maintenanceVehicles);

        model.addAttribute("availablePct", availablePct);
        model.addAttribute("inUsePct", inUsePct);
        model.addAttribute("maintenancePct", maintenancePct);

        model.addAttribute("totalDrivers", dashboardService.getTotalDrivers());
        model.addAttribute("totalTrips", dashboardService.getTotalTrips());
        model.addAttribute("ongoingTrips", dashboardService.getOngoingTrips());
        model.addAttribute("completedTrips", dashboardService.getCompletedTrips());
        model.addAttribute("pendingTrips", dashboardService.getPendingTrips());
        model.addAttribute("totalMaintenanceCost", dashboardService.getTotalMaintenanceCost());

        model.addAttribute("recentTrips", dashboardService.getRecentTrips());
        model.addAttribute("recentMaintenance", dashboardService.getRecentMaintenance());
        model.addAttribute("allVehicles", dashboardService.getAllVehicles());
        model.addAttribute("typeLabels", new ArrayList<>(typeDistribution.keySet()));
        model.addAttribute("typeCounts", new ArrayList<>(typeDistribution.values()));
        model.addAttribute("typeDistribution", typeDistribution);

        return "dashboard";
    }
}
