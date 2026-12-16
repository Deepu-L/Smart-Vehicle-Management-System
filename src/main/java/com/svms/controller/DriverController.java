package com.svms.controller;

import com.svms.entity.Driver;
import com.svms.entity.Trip;
import com.svms.entity.Vehicle;
import com.svms.repository.TripRepository;
import com.svms.service.DriverService;
import com.svms.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/drivers")
public class DriverController {

    private final DriverService driverService;
    private final VehicleService vehicleService;
    private final TripRepository tripRepository;

    public DriverController(DriverService driverService,
                            VehicleService vehicleService,
                            TripRepository tripRepository) {
        this.driverService = driverService;
        this.vehicleService = vehicleService;
        this.tripRepository = tripRepository;
    }

    @GetMapping
    public String listDrivers(@RequestParam(required = false) String search,
                              @RequestParam(required = false) String assigned,
                              Model model) {
        model.addAttribute("pageTitle", "Driver Management");
        model.addAttribute("drivers", driverService.search(search, assigned));
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedAssigned", assigned != null ? assigned : "");
        model.addAttribute("driverForm", new Driver());
        model.addAttribute("totalDrivers", driverService.countTotal());
        return "drivers";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDriverDetails(@PathVariable Long id) {
        Driver d = driverService.findById(id);
        List<Trip> recentTrips = tripRepository.findTop5ByDriverOrderByTripDateDescIdDesc(d);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", d.getId());
        payload.put("formattedId", d.getFormattedId());
        payload.put("driverName", d.getDriverName());
        payload.put("contactNumber", d.getContactNumber());
        payload.put("licenceNumber", d.getLicenceNumber());
        payload.put("totalTrips", tripRepository.countByDriver(d));

        Vehicle v = d.getAssignedVehicle();
        if (v != null) {
            payload.put("assignedVehicle", Map.of(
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
        } else {
            payload.put("assignedVehicle", null);
        }

        payload.put("recentTrips", recentTrips.stream().map(t -> Map.of(
                "formattedId", t.getFormattedId(),
                "route", t.getStartLocation() + " \u2192 " + t.getDestination(),
                "vehicleNumber", t.getVehicle().getVehicleNumber(),
                "vehicleType", t.getVehicle().getVehicleType(),
                "date", t.getTripDate().toString(),
                "status", t.getStatus().name(),
                "statusDisplay", t.getStatus().getDisplayName()
        )).toList());

        return ResponseEntity.ok(payload);
    }

    @PostMapping("/save")
    public String saveDriver(@Valid @ModelAttribute("driverForm") Driver driver,
                             BindingResult bindingResult,
                             @RequestParam(required = false) Long vehicleId,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .findFirst()
                    .orElse("Please check the driver details and try again.");
            redirectAttributes.addFlashAttribute("errorMessage", message);
            return "redirect:/drivers";
        }

        try {
            boolean isNew = (driver.getId() == null);
            Driver saved = driverService.save(driver, vehicleId);
            redirectAttributes.addFlashAttribute("successMessage",
                    (isNew ? "Driver added successfully: " : "Driver updated successfully: ")
                    + saved.getDriverName());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/drivers";
    }

    @PostMapping("/delete/{id}")
    public String deleteDriver(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            driverService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Driver removed successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to delete driver: " + ex.getMessage());
        }
        return "redirect:/drivers";
    }
}
