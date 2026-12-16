package com.svms;

import com.svms.entity.*;
import com.svms.repository.*;
import com.svms.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SmartVehicleManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private TripService tripService;

    @Autowired
    private MaintenanceService maintenanceService;

    private MockHttpSession loginAsAdmin() throws Exception {
        MvcResult loginPage = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginPage.getRequest().getSession(false);
        CsrfToken csrf = (CsrfToken) loginPage.getRequest().getAttribute(CsrfToken.class.getName());

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", "admin")
                        .param("password", "admin123")
                        .param(csrf.getParameterName(), csrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        return (MockHttpSession) loginResult.getRequest().getSession(false);
    }

    private CsrfToken fetchCsrfToken(MockHttpSession session, String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url).session(session))
                .andExpect(status().isOk())
                .andReturn();
        return (CsrfToken) result.getRequest().getAttribute(CsrfToken.class.getName());
    }

    @Test
    void loginPageLoadsSuccessfully() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void unauthenticatedUserRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void allMainPagesRenderForAuthenticatedUser() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("allVehicles"));
        mockMvc.perform(get("/vehicles").session(session)).andExpect(status().isOk()).andExpect(view().name("vehicles"));
        mockMvc.perform(get("/drivers").session(session)).andExpect(status().isOk()).andExpect(view().name("drivers"));
        mockMvc.perform(get("/trips").session(session)).andExpect(status().isOk()).andExpect(view().name("trips"));
        mockMvc.perform(get("/maintenance").session(session)).andExpect(status().isOk()).andExpect(view().name("maintenance"));
        mockMvc.perform(get("/reports").session(session)).andExpect(status().isOk()).andExpect(view().name("reports"));
        mockMvc.perform(get("/settings").session(session)).andExpect(status().isOk()).andExpect(view().name("settings"));
        mockMvc.perform(get("/search").param("q", "Innova").session(session)).andExpect(status().isOk()).andExpect(view().name("search"));

        mockMvc.perform(get("/drivers").param("assigned", "ASSIGNED").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("drivers"));
        mockMvc.perform(get("/drivers").param("assigned", "UNASSIGNED").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("drivers"));
        mockMvc.perform(get("/reports/export/csv").session(session))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/csv")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vehicle ID,Vehicle Number")));
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());

        Vehicle firstVehicle = vehicleRepository.findAll().get(0);
        Driver firstDriver = driverRepository.findAll().get(0);
        Trip firstTrip = tripRepository.findAll().get(0);
        MaintenanceRecord firstMaint = maintenanceRepository.findAll().get(0);
        mockMvc.perform(get("/vehicles/" + firstVehicle.getId() + "/details").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleNumber").value(firstVehicle.getVehicleNumber()));
        mockMvc.perform(get("/drivers/" + firstDriver.getId() + "/details").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverName").value(firstDriver.getDriverName()));
        mockMvc.perform(get("/trips/" + firstTrip.getId() + "/details").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formattedId").value(firstTrip.getFormattedId()));
        mockMvc.perform(get("/maintenance/" + firstMaint.getId() + "/details").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formattedId").value(firstMaint.getFormattedId()));
    }

    @Test
    void vehicleCrudFlowWorks() throws Exception {
        MockHttpSession session = loginAsAdmin();
        CsrfToken csrf = fetchCsrfToken(session, "/vehicles");
        long initialCount = vehicleRepository.count();

        mockMvc.perform(post("/vehicles/save")
                        .session(session)
                        .param(csrf.getParameterName(), csrf.getToken())
                        .param("vehicleNumber", "KA-99-ZZ-1010")
                        .param("vehicleName", "Test Fleet SUV")
                        .param("vehicleType", "SUV")
                        .param("model", "2025 Alpha")
                        .param("fuelType", "Electric")
                        .param("registrationDate", LocalDate.now().toString())
                        .param("status", "AVAILABLE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vehicles"))
                .andExpect(flash().attributeExists("successMessage"));

        assertThat(vehicleRepository.count()).isEqualTo(initialCount + 1);
        Vehicle created = vehicleRepository.findByVehicleNumberIgnoreCase("KA-99-ZZ-1010").orElseThrow();

        CsrfToken deleteCsrf = fetchCsrfToken(session, "/vehicles");
        mockMvc.perform(post("/vehicles/delete/" + created.getId())
                        .session(session)
                        .param(deleteCsrf.getParameterName(), deleteCsrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vehicles"));

        assertThat(vehicleRepository.count()).isEqualTo(initialCount);
    }

    @Test
    void seededSampleDataAndStatusSyncWork() {
        assertThat(vehicleRepository.count()).isGreaterThanOrEqualTo(8);
        assertThat(driverRepository.count()).isGreaterThanOrEqualTo(6);
        assertThat(tripRepository.count()).isGreaterThanOrEqualTo(8);
        assertThat(maintenanceRepository.count()).isGreaterThanOrEqualTo(6);

        Vehicle availableVehicle = vehicleRepository.searchVehicles(null, VehicleStatus.AVAILABLE).get(0);
        Driver driver = driverRepository.findAll().get(0);

        Trip trip = new Trip();
        trip.setStartLocation("Test Origin");
        trip.setDestination("Test Destination");
        trip.setTripDate(LocalDate.now());
        trip.setStatus(TripStatus.ONGOING);
        Trip savedTrip = tripService.save(trip, availableVehicle.getId(), driver.getId());

        assertThat(vehicleRepository.findById(availableVehicle.getId()).orElseThrow().getStatus())
                .isEqualTo(VehicleStatus.IN_USE);

        tripService.updateStatus(savedTrip.getId(), TripStatus.COMPLETED);
        assertThat(vehicleRepository.findById(availableVehicle.getId()).orElseThrow().getStatus())
                .isEqualTo(VehicleStatus.AVAILABLE);

        MaintenanceRecord rec = new MaintenanceRecord();
        rec.setMaintenanceDate(LocalDate.now());
        rec.setDescription("Routine inspection");
        rec.setCost(new BigDecimal("1200.00"));
        rec.setStatus(MaintenanceStatus.IN_PROGRESS);
        MaintenanceRecord savedRec = maintenanceService.save(rec, availableVehicle.getId());

        assertThat(vehicleRepository.findById(availableVehicle.getId()).orElseThrow().getStatus())
                .isEqualTo(VehicleStatus.MAINTENANCE);

        maintenanceService.delete(savedRec.getId());
        tripService.delete(savedTrip.getId());

        assertThat(vehicleRepository.findById(availableVehicle.getId()).orElseThrow().getStatus())
                .isEqualTo(VehicleStatus.AVAILABLE);
    }
}
