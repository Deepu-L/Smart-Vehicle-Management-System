package com.svms.controller;

import com.svms.entity.MaintenanceRecord;
import com.svms.entity.MaintenanceStatus;
import com.svms.entity.Vehicle;
import com.svms.service.MaintenanceService;
import com.svms.service.VehicleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    private final VehicleService vehicleService;

    public MaintenanceController(MaintenanceService maintenanceService,
                                 VehicleService vehicleService) {
        this.maintenanceService = maintenanceService;
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public String listMaintenance(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) String status,
                                  Model model) {
        MaintenanceStatus filterStatus = parseStatus(status);

        model.addAttribute("pageTitle", "Maintenance Management");
        model.addAttribute("records", maintenanceService.search(search, filterStatus));
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedStatus", status != null ? status : "");
        model.addAttribute("statuses", MaintenanceStatus.values());
        model.addAttribute("todayDate", LocalDate.now());

        model.addAttribute("totalRecords", maintenanceService.countTotal());
        model.addAttribute("scheduledCount", maintenanceService.countByStatus(MaintenanceStatus.SCHEDULED));
        model.addAttribute("inProgressCount", maintenanceService.countByStatus(MaintenanceStatus.IN_PROGRESS));
        model.addAttribute("completedCount", maintenanceService.countByStatus(MaintenanceStatus.COMPLETED));
        model.addAttribute("totalCost", maintenanceService.getTotalCost());

        return "maintenance";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getMaintenanceDetails(@PathVariable Long id) {
        MaintenanceRecord rec = maintenanceService.findById(id);
        Vehicle v = rec.getVehicle();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", rec.getId());
        payload.put("formattedId", rec.getFormattedId());
        payload.put("maintenanceDate", rec.getMaintenanceDate().toString());
        payload.put("description", rec.getDescription());
        payload.put("cost", rec.getCost());
        payload.put("status", rec.getStatus().name());
        payload.put("statusDisplay", rec.getStatus().getDisplayName());
        payload.put("vehicleServiceCount", maintenanceService.countByVehicle(v));
        payload.put("vehicleTotalCost", maintenanceService.getTotalCostByVehicle(v));

        payload.put("vehicle", Map.of(
                "id", v.getId(),
                "formattedId", v.getFormattedId(),
                "vehicleNumber", v.getVehicleNumber(),
                "vehicleName", v.getVehicleName(),
                "vehicleType", v.getVehicleType(),
                "model", v.getModel(),
                "fuelType", v.getFuelType(),
                "status", v.getStatus().name(),
                "statusDisplay", v.getStatus().getDisplayName()
        ));

        return ResponseEntity.ok(payload);
    }

    @PostMapping("/save")
    public String saveMaintenance(@RequestParam(required = false) Long id,
                                  @RequestParam(required = false) Long vehicleId,
                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate maintenanceDate,
                                  @RequestParam String description,
                                  @RequestParam BigDecimal cost,
                                  @RequestParam MaintenanceStatus status,
                                  RedirectAttributes redirectAttributes) {
        if (vehicleId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a vehicle.");
            return "redirect:/maintenance";
        }
        if (description == null || description.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Maintenance description is required.");
            return "redirect:/maintenance";
        }
        if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Maintenance cost must be 0 or greater.");
            return "redirect:/maintenance";
        }

        try {
            MaintenanceRecord record = new MaintenanceRecord();
            record.setId(id);
            record.setMaintenanceDate(maintenanceDate);
            record.setDescription(description);
            record.setCost(cost);
            record.setStatus(status);

            boolean isNew = (id == null);
            maintenanceService.save(record, vehicleId);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "Maintenance record added successfully." : "Maintenance record updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/maintenance";
    }

    @PostMapping("/status/{id}")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam MaintenanceStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            maintenanceService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Maintenance status updated to " + status.getDisplayName() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/maintenance";
    }

    @PostMapping("/delete/{id}")
    public String deleteRecord(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            maintenanceService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Maintenance record deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to delete record: " + ex.getMessage());
        }
        return "redirect:/maintenance";
    }

    private MaintenanceStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return MaintenanceStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
