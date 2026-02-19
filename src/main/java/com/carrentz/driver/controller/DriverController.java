package com.carrentz.driver.controller;

import com.carrentz.driver.dto.DriverRequest;
import com.carrentz.driver.dto.DriverResponse;
import com.carrentz.file.service.FileService; // --- NEW: Import added ---
import com.carrentz.driver.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // --- NEW: Import added ---

import java.io.IOException; // --- NEW: Import added ---
import java.util.Map; // --- NEW: Import added ---

@RestController
@RequestMapping("/api/v1/admin/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;
    private final FileService fileService; // --- NEW: Inject FileService ---

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(@Valid @RequestBody DriverRequest driverRequest) {
        DriverResponse createdDriver = driverService.createDriver(driverRequest);
        return new ResponseEntity<>(createdDriver, HttpStatus.CREATED);
    }

    // --- NEW: Endpoint for bulk CSV upload ---
    @PostMapping("/bulk-upload")
    public ResponseEntity<Map<String, Object>> bulkUploadDrivers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please upload a CSV file."));
        }
        try {
            Map<String, Object> result = fileService.bulkUploadDrivers(file);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to process the file: " + e.getMessage()));
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getDriverById(@PathVariable Long id) {
        DriverResponse driver = driverService.getDriverById(id);
        return ResponseEntity.ok(driver);
    }

    @GetMapping
    public ResponseEntity<Page<DriverResponse>> getAllDrivers(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(driverService.getAllDrivers(pageable, search));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> updateDriver(@PathVariable Long id, @Valid @RequestBody DriverRequest driverRequest) {
        DriverResponse updatedDriver = driverService.updateDriver(id, driverRequest);
        return ResponseEntity.ok(updatedDriver);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/serviceable")
    public ResponseEntity<DriverResponse> updateServiceability(@PathVariable Long id, @RequestParam boolean serviceable) {
        DriverResponse updatedDriver = driverService.updateServiceability(id, serviceable);
        return ResponseEntity.ok(updatedDriver);
    }

    @PatchMapping("/{id}/available")
    public ResponseEntity<DriverResponse> updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        DriverResponse updatedDriver = driverService.updateAvailability(id, available);
        return ResponseEntity.ok(updatedDriver);
    }
}
