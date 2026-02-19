package com.carrentz.file.service;

import com.carrentz.driver.dto.DriverRequest;
import com.carrentz.vehicle.dto.VehicleRequest;
import com.carrentz.vehicle.enums.VehicleTypeEnums;
import com.carrentz.driver.service.DriverService;
import com.carrentz.vehicle.service.VehicleService;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {

    private final VehicleService vehicleService;
    private final DriverService driverService;

    @Override
    public Map<String, Object> bulkUploadVehicles(MultipartFile file) throws IOException {
        log.info("Starting bulk vehicle upload from file: {}", file.getOriginalFilename());
        List<VehicleRequest> vehicleRequests = parseCsv(file, VehicleRequest.class);
        return processVehicleUpload(vehicleRequests);
    }

    @Override
    public Map<String, Object> bulkUploadDrivers(MultipartFile file) throws IOException {
        log.info("Starting bulk driver upload from file: {}", file.getOriginalFilename());
        List<DriverRequest> driverRequests = parseCsv(file, DriverRequest.class);
        return processDriverUpload(driverRequests);
    }

    /**
     * Generic method to parse a CSV file into a list of DTOs.
     *
     * @param file The CSV file.
     * @param clazz The target class for the DTOs.
     * @return A list of parsed DTOs.
     * @throws IOException If the file cannot be read.
     */
    private <T> List<T> parseCsv(MultipartFile file, Class<T> clazz) throws IOException {
        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            HeaderColumnNameMappingStrategy<T> strategy = new HeaderColumnNameMappingStrategy<>();
            strategy.setType(clazz);

            CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withMappingStrategy(strategy)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .build();

            return csvToBean.parse();
        }
    }

    /**
     * Processes the list of vehicle requests, validates them, and creates them.
     *
     * @param requests The list of vehicle DTOs from the CSV.
     * @return A map containing the count of successful uploads and a list of errors.
     */
    private Map<String, Object> processVehicleUpload(List<VehicleRequest> requests) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (int i = 0; i < requests.size(); i++) {
            VehicleRequest request = requests.get(i);
            int rowNum = i + 2; // CSV row number (accounting for header)
            try {
                // Basic validation
                if (request.getName() == null || request.getNumberPlate() == null || request.getVehicleType() == null) {
                    throw new IllegalArgumentException("Name, NumberPlate, and VehicleType are required fields.");
                }
                // Setting default values if not provided in CSV
                request.setServiceable(request.getServiceable() != null ? request.getServiceable() : true);
                request.setAvailable(request.getAvailable() != null ? request.getAvailable() : true);

                vehicleService.createVehicle(request);
                successCount++;
            } catch (Exception e) {
                log.error("Error processing vehicle on row {}: {}", rowNum, e.getMessage());
                errors.add("Row " + rowNum + ": " + e.getMessage());
            }
        }
        return createResponseMap(successCount, errors);
    }

    /**
     * Processes the list of driver requests, validates them, and creates them.
     *
     * @param requests The list of driver DTOs from the CSV.
     * @return A map containing the count of successful uploads and a list of errors.
     */
    private Map<String, Object> processDriverUpload(List<DriverRequest> requests) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (int i = 0; i < requests.size(); i++) {
            DriverRequest request = requests.get(i);
            int rowNum = i + 2; // CSV row number
            try {
                // Manually parse date as CsvToBean might not handle it perfectly
                if (request.getDob() == null) {
                    throw new IllegalArgumentException("Date of birth (dob) is required.");
                }
                // Additional validation can be added here
                if (request.getFirstName() == null || request.getLastName() == null || request.getLicenseNumber() == null || request.getContactNumber() == null) {
                    throw new IllegalArgumentException("FirstName, LastName, LicenseNumber, and ContactNumber are required.");
                }

                request.setServiceable(request.getServiceable() != null ? request.getServiceable() : true);
                request.setAvailable(request.getAvailable() != null ? request.getAvailable() : true);

                driverService.createDriver(request);
                successCount++;
            } catch (Exception e) {
                log.error("Error processing driver on row {}: {}", rowNum, e.getMessage());
                errors.add("Row " + rowNum + ": " + e.getMessage());
            }
        }
        return createResponseMap(successCount, errors);
    }

    /**
     * Creates a standardized response map for the bulk upload result.
     *
     * @param successCount The number of successfully created records.
     * @param errors A list of error messages for failed records.
     * @return A map containing the summary.
     */
    private Map<String, Object> createResponseMap(int successCount, List<String> errors) {
        Map<String, Object> response = new HashMap<>();
        response.put("successfulUploads", successCount);
        response.put("errors", errors);
        response.put("totalRecordsProcessed", successCount + errors.size());
        return response;
    }
}
