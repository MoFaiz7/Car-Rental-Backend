package com.carrentz.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Service interface for handling file uploads and processing, such as bulk CSV imports.
 */
public interface FileService {

    /**
     * Processes a CSV file to bulk upload vehicle data.
     *
     * @param file The multipart file containing vehicle data in CSV format.
     * @return A map summarizing the results, e.g., number of successful imports and any errors.
     * @throws IOException if an error occurs while reading the file.
     */
    Map<String, Object> bulkUploadVehicles(MultipartFile file) throws IOException;

    /**
     * Processes a CSV file to bulk upload driver data.
     *
     * @param file The multipart file containing driver data in CSV format.
     * @return A map summarizing the results, e.g., number of successful imports and any errors.
     * @throws IOException if an error occurs while reading the file.
     */
    Map<String, Object> bulkUploadDrivers(MultipartFile file) throws IOException;
}
