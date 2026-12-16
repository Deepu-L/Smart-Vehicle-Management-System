package com.svms.controller;

import com.svms.entity.Driver;
import com.svms.entity.MaintenanceRecord;
import com.svms.entity.Trip;
import com.svms.entity.Vehicle;
import com.svms.entity.VehicleStatus;
import com.svms.repository.DriverRepository;
import com.svms.repository.MaintenanceRepository;
import com.svms.repository.TripRepository;
import com.svms.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final MaintenanceRepository maintenanceRepository;

    public VehicleController(VehicleService vehicleService,
                             DriverRepository driverRepository,
                             TripRepository tripRepository,
                             MaintenanceRepository maintenanceRepository) {
        this.vehicleService = vehicleService;
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @GetMapping
    public String listVehicles(@RequestParam(required = false) String search,
                               @RequestParam(required = false) String status,
                               Model model) {
        VehicleStatus filterStatus = parseStatus(status);
        List<Vehicle> vehicles = vehicleService.search(search, filterStatus);

        Vehicle defaultVehicle = new Vehicle();
        defaultVehicle.setRegistrationDate(LocalDate.now());
        defaultVehicle.setStatus(VehicleStatus.AVAILABLE);

        model.addAttribute("pageTitle", "Vehicle Management");
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedStatus", status != null ? status : "");
        model.addAttribute("statuses", VehicleStatus.values());
        model.addAttribute("vehicleForm", defaultVehicle);

        model.addAttribute("totalCount", vehicleService.countTotal());
        model.addAttribute("availableCount", vehicleService.countByStatus(VehicleStatus.AVAILABLE));
        model.addAttribute("inUseCount", vehicleService.countByStatus(VehicleStatus.IN_USE));
        model.addAttribute("maintenanceCount", vehicleService.countByStatus(VehicleStatus.MAINTENANCE));

        return "vehicles";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getVehicleDetails(@PathVariable Long id) {
        Vehicle v = vehicleService.findById(id);
        List<Driver> drivers = driverRepository.findByAssignedVehicle(v);
        List<Trip> recentTrips = tripRepository.findTop5ByVehicleOrderByTripDateDescIdDesc(v);
        List<MaintenanceRecord> recentMaint = maintenanceRepository.findTop5ByVehicleOrderByMaintenanceDateDescIdDesc(v);
        BigDecimal totalCost = maintenanceRepository.getMaintenanceCostByVehicle(v);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", v.getId());
        payload.put("formattedId", v.getFormattedId());
        payload.put("vehicleNumber", v.getVehicleNumber());
        payload.put("vehicleName", v.getVehicleName());
        payload.put("vehicleType", v.getVehicleType());
        payload.put("model", v.getModel());
        payload.put("fuelType", v.getFuelType());
        payload.put("registrationDate", v.getRegistrationDate().toString());
        payload.put("status", v.getStatus().name());
        payload.put("statusDisplay", v.getStatus().getDisplayName());
        payload.put("totalTrips", tripRepository.countByVehicle(v));
        payload.put("totalMaintenance", maintenanceRepository.countByVehicle(v));
        payload.put("totalMaintenanceCost", totalCost != null ? totalCost : BigDecimal.ZERO);

        payload.put("assignedDrivers", drivers.stream().map(d -> Map.of(
                "id", d.getId(),
                "formattedId", d.getFormattedId(),
                "name", d.getDriverName(),
                "contact", d.getContactNumber(),
                "licence", d.getLicenceNumber()
        )).toList());

        payload.put("recentTrips", recentTrips.stream().map(t -> Map.of(
                "formattedId", t.getFormattedId(),
                "route", t.getStartLocation() + " \u2192 " + t.getDestination(),
                "driver", t.getDriver().getDriverName(),
                "date", t.getTripDate().toString(),
                "status", t.getStatus().name(),
                "statusDisplay", t.getStatus().getDisplayName()
        )).toList());

        payload.put("recentMaintenance", recentMaint.stream().map(m -> Map.of(
                "formattedId", m.getFormattedId(),
                "date", m.getMaintenanceDate().toString(),
                "description", m.getDescription(),
                "cost", m.getCost(),
                "status", m.getStatus().name(),
                "statusDisplay", m.getStatus().getDisplayName()
        )).toList());

        return ResponseEntity.ok(payload);
    }

    @PostMapping("/save")
    public String saveVehicle(@Valid @ModelAttribute("vehicleForm") Vehicle vehicle,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .findFirst()
                    .orElse("Please check the vehicle details and try again.");
            redirectAttributes.addFlashAttribute("errorMessage", message);
            return "redirect:/vehicles";
        }

        try {
            boolean isNew = (vehicle.getId() == null);
            Vehicle saved = vehicleService.save(vehicle);
            redirectAttributes.addFlashAttribute("successMessage",
                    (isNew ? "Vehicle added successfully: " : "Vehicle updated successfully: ")
                    + saved.getVehicleNumber());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vehicles";
    }

    @PostMapping("/delete/{id}")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            vehicleService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Vehicle removed successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to delete vehicle: " + ex.getMessage());
        }
        return "redirect:/vehicles";
    }

    private VehicleStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return VehicleStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
