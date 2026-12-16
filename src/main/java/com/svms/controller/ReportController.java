package com.svms.controller;

import com.svms.dto.VehicleUsageStat;
import com.svms.service.DashboardService;
import com.svms.service.MaintenanceService;
import com.svms.service.TripService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final DashboardService dashboardService;
    private final TripService tripService;
    private final MaintenanceService maintenanceService;

    public ReportController(DashboardService dashboardService,
                            TripService tripService,
                            MaintenanceService maintenanceService) {
        this.dashboardService = dashboardService;
        this.tripService = tripService;
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    public String viewReports(Model model) {
        model.addAttribute("pageTitle", "Fleet Reports");
        model.addAttribute("reportDate", LocalDate.now());

        model.addAttribute("totalVehicles", dashboardService.getTotalVehicles());
        model.addAttribute("availableVehicles", dashboardService.getAvailableVehicles());
        model.addAttribute("inUseVehicles", dashboardService.getInUseVehicles());
        model.addAttribute("maintenanceVehicles", dashboardService.getMaintenanceVehicles());
        model.addAttribute("totalDrivers", dashboardService.getTotalDrivers());

        model.addAttribute("totalTrips", dashboardService.getTotalTrips());
        model.addAttribute("completedTrips", dashboardService.getCompletedTrips());
        model.addAttribute("ongoingTrips", dashboardService.getOngoingTrips());
        model.addAttribute("pendingTrips", dashboardService.getPendingTrips());

        model.addAttribute("totalMaintenanceRecords", dashboardService.getTotalMaintenanceRecords());
        model.addAttribute("totalMaintenanceCost", dashboardService.getTotalMaintenanceCost());

        model.addAttribute("usageStats", dashboardService.getVehicleUsageStats());
        model.addAttribute("typeDistribution", dashboardService.getVehicleTypeDistribution());
        model.addAttribute("fuelDistribution", dashboardService.getFuelTypeDistribution());
        model.addAttribute("recentTrips", tripService.findAll());
        model.addAttribute("maintenanceRecords", maintenanceService.findAll());

        return "reports";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportFleetUsageCsv() {
        List<VehicleUsageStat> stats = dashboardService.getVehicleUsageStats();
        StringBuilder csv = new StringBuilder();
        csv.append("Vehicle ID,Vehicle Number,Vehicle Name,Type,Model,Fuel Type,Registration Date,Status,Total Trips,Completed Trips,Service Records,Maintenance Cost\n");

        for (VehicleUsageStat stat : stats) {
            var v = stat.getVehicle();
            csv.append(escapeCsv(v.getFormattedId())).append(',')
               .append(escapeCsv(v.getVehicleNumber())).append(',')
               .append(escapeCsv(v.getVehicleName())).append(',')
               .append(escapeCsv(v.getVehicleType())).append(',')
               .append(escapeCsv(v.getModel())).append(',')
               .append(escapeCsv(v.getFuelType())).append(',')
               .append(escapeCsv(v.getRegistrationDate().toString())).append(',')
               .append(escapeCsv(v.getStatus().getDisplayName())).append(',')
               .append(stat.getTotalTrips()).append(',')
               .append(stat.getCompletedTrips()).append(',')
               .append(stat.getMaintenanceCount()).append(',')
               .append(stat.getMaintenanceCost()).append('\n');
        }

        String filename = "fleetpulse-report-" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
