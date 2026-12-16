package com.svms.controller;

import com.svms.entity.Driver;
import com.svms.entity.Trip;
import com.svms.entity.TripStatus;
import com.svms.entity.Vehicle;
import com.svms.service.DriverService;
import com.svms.service.TripService;
import com.svms.service.VehicleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;
    private final VehicleService vehicleService;
    private final DriverService driverService;

    public TripController(TripService tripService,
                          VehicleService vehicleService,
                          DriverService driverService) {
        this.tripService = tripService;
        this.vehicleService = vehicleService;
        this.driverService = driverService;
    }

    @GetMapping
    public String listTrips(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String status,
                            Model model) {
        TripStatus filterStatus = parseStatus(status);

        model.addAttribute("pageTitle", "Trip Management");
        model.addAttribute("trips", tripService.search(search, filterStatus));
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("drivers", driverService.findAll());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedStatus", status != null ? status : "");
        model.addAttribute("statuses", TripStatus.values());
        model.addAttribute("todayDate", LocalDate.now());

        model.addAttribute("totalTrips", tripService.countTotal());
        model.addAttribute("pendingCount", tripService.countByStatus(TripStatus.PENDING));
        model.addAttribute("ongoingCount", tripService.countByStatus(TripStatus.ONGOING));
        model.addAttribute("completedCount", tripService.countByStatus(TripStatus.COMPLETED));

        return "trips";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTripDetails(@PathVariable Long id) {
        Trip t = tripService.findById(id);
        Vehicle v = t.getVehicle();
        Driver d = t.getDriver();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", t.getId());
        payload.put("formattedId", t.getFormattedId());
        payload.put("startLocation", t.getStartLocation());
        payload.put("destination", t.getDestination());
        payload.put("tripDate", t.getTripDate().toString());
        payload.put("status", t.getStatus().name());
        payload.put("statusDisplay", t.getStatus().getDisplayName());
        payload.put("notes", t.getNotes() != null ? t.getNotes() : "");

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

        payload.put("driver", Map.of(
                "id", d.getId(),
                "formattedId", d.getFormattedId(),
                "driverName", d.getDriverName(),
                "contactNumber", d.getContactNumber(),
                "licenceNumber", d.getLicenceNumber()
        ));

        return ResponseEntity.ok(payload);
    }

    @PostMapping("/save")
    public String saveTrip(@RequestParam(required = false) Long id,
                           @RequestParam(required = false) Long vehicleId,
                           @RequestParam(required = false) Long driverId,
                           @RequestParam String startLocation,
                           @RequestParam String destination,
                           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tripDate,
                           @RequestParam TripStatus status,
                           @RequestParam(required = false) String notes,
                           RedirectAttributes redirectAttributes) {
        if (vehicleId == null || driverId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Both vehicle and driver are required.");
            return "redirect:/trips";
        }
        if (startLocation == null || startLocation.isBlank() || destination == null || destination.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Starting location and destination are required.");
            return "redirect:/trips";
        }

        try {
            Trip trip = new Trip();
            trip.setId(id);
            trip.setStartLocation(startLocation);
            trip.setDestination(destination);
            trip.setTripDate(tripDate);
            trip.setStatus(status);
            trip.setNotes(notes);

            boolean isNew = (id == null);
            tripService.save(trip, vehicleId, driverId);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "New trip scheduled successfully." : "Trip details updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/trips";
    }

    @PostMapping("/status/{id}")
    public String updateTripStatus(@PathVariable Long id,
                                   @RequestParam TripStatus status,
                                   RedirectAttributes redirectAttributes) {
        try {
            tripService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Trip status updated to " + status.getDisplayName() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/trips";
    }

    @PostMapping("/delete/{id}")
    public String deleteTrip(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tripService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Trip record deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to delete trip: " + ex.getMessage());
        }
        return "redirect:/trips";
    }

    private TripStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return TripStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
