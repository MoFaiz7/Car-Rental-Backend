package com.carrentz.common.config;

import com.carrentz.auth.model.Role;
import com.carrentz.driver.entity.Driver;
import com.carrentz.driver.repository.DriverRepository;
import com.carrentz.user.entity.User;
import com.carrentz.user.repository.UserRepository;
import com.carrentz.vehicle.entity.Vehicle;
import com.carrentz.vehicle.enums.VehicleTypeEnums;
import com.carrentz.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds the database with sample data for local development.
 * Only runs when the "local" Spring profile is active.
 */
@Configuration
@Profile("local")
@RequiredArgsConstructor
@Slf4j
public class SeedDataInitializer {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Order(2) // Run after AdminInitializationConfig (Order 1 by default)
    public CommandLineRunner seedData() {
        return args -> {
            seedUsers();
            seedVehicles();
            seedDrivers();
            log.info("========== Seed data initialization complete ==========");
        };
    }

    private void seedUsers() {
        if (userRepository.count() > 1) { // Admin already exists
            log.info("Users already seeded. Skipping.");
            return;
        }

        List<User> users = List.of(
                User.builder()
                        .firstName("Rahul")
                        .lastName("Sharma")
                        .username("rahul@email.com")
                        .phoneNumber("9876543210")
                        .password(passwordEncoder.encode("User@123"))
                        .role(Role.USER)
                        .isEnabled(true)
                        .build(),
                User.builder()
                        .firstName("Priya")
                        .lastName("Patel")
                        .username("priya@email.com")
                        .phoneNumber("9876543211")
                        .password(passwordEncoder.encode("User@123"))
                        .role(Role.USER)
                        .isEnabled(true)
                        .build(),
                User.builder()
                        .firstName("Amit")
                        .lastName("Kumar")
                        .username("amit@email.com")
                        .phoneNumber("9876543212")
                        .password(passwordEncoder.encode("User@123"))
                        .role(Role.USER)
                        .isEnabled(true)
                        .build());

        userRepository.saveAll(users);
        log.info("Seeded {} users", users.size());
    }

    private void seedVehicles() {
        if (vehicleRepository.count() > 0) {
            log.info("Vehicles already seeded. Skipping.");
            return;
        }

        List<Vehicle> vehicles = List.of(
                // Sedans
                Vehicle.builder()
                        .name("Toyota Camry")
                        .capacity(4)
                        .vehicleType(VehicleTypeEnums.SEDAN)
                        .numberPlate("MH-01-AB-1234")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Vehicle.builder()
                        .name("Honda City")
                        .capacity(4)
                        .vehicleType(VehicleTypeEnums.SEDAN)
                        .numberPlate("MH-02-CD-5678")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Vehicle.builder()
                        .name("Hyundai Verna")
                        .capacity(4)
                        .vehicleType(VehicleTypeEnums.SEDAN)
                        .numberPlate("MH-03-EF-9012")
                        .serviceable(true)
                        .available(false) // Currently on a trip
                        .build(),

                // SUVs
                Vehicle.builder()
                        .name("Toyota Fortuner")
                        .capacity(6)
                        .vehicleType(VehicleTypeEnums.SUV)
                        .numberPlate("MH-04-GH-3456")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Vehicle.builder()
                        .name("Mahindra Scorpio")
                        .capacity(6)
                        .vehicleType(VehicleTypeEnums.SUV)
                        .numberPlate("MH-05-IJ-7890")
                        .serviceable(true)
                        .available(true)
                        .build(),

                // Hatchbacks
                Vehicle.builder()
                        .name("Maruti Swift")
                        .capacity(4)
                        .vehicleType(VehicleTypeEnums.HATCHBACK)
                        .numberPlate("MH-06-KL-2345")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Vehicle.builder()
                        .name("Hyundai i20")
                        .capacity(4)
                        .vehicleType(VehicleTypeEnums.HATCHBACK)
                        .numberPlate("MH-07-MN-6789")
                        .serviceable(false) // Under maintenance
                        .available(false)
                        .build());

        vehicleRepository.saveAll(vehicles);
        log.info("Seeded {} vehicles (Sedans: 3, SUVs: 2, Hatchbacks: 2)", vehicles.size());
    }

    private void seedDrivers() {
        if (driverRepository.count() > 0) {
            log.info("Drivers already seeded. Skipping.");
            return;
        }

        List<Driver> drivers = List.of(
                Driver.builder()
                        .firstName("Rajesh")
                        .lastName("Verma")
                        .licenseNumber("MH-DL-2019-001234")
                        .dob(LocalDate.of(1985, 3, 15))
                        .contactNumber("9988776601")
                        .address("45, MG Road, Andheri West, Mumbai")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Driver.builder()
                        .firstName("Suresh")
                        .lastName("Yadav")
                        .licenseNumber("MH-DL-2020-005678")
                        .dob(LocalDate.of(1990, 7, 22))
                        .contactNumber("9988776602")
                        .address("12, Station Road, Bandra East, Mumbai")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Driver.builder()
                        .firstName("Vikram")
                        .lastName("Singh")
                        .licenseNumber("MH-DL-2018-009012")
                        .dob(LocalDate.of(1988, 11, 5))
                        .contactNumber("9988776603")
                        .address("78, Link Road, Juhu, Mumbai")
                        .serviceable(true)
                        .available(false) // Currently on a trip
                        .build(),
                Driver.builder()
                        .firstName("Manoj")
                        .lastName("Tiwari")
                        .licenseNumber("MH-DL-2021-003456")
                        .dob(LocalDate.of(1992, 1, 30))
                        .contactNumber("9988776604")
                        .address("23, Hill Road, Dadar, Mumbai")
                        .serviceable(true)
                        .available(true)
                        .build(),
                Driver.builder()
                        .firstName("Deepak")
                        .lastName("Chauhan")
                        .licenseNumber("MH-DL-2017-007890")
                        .dob(LocalDate.of(1982, 9, 18))
                        .contactNumber("9988776605")
                        .address("56, JVLR, Powai, Mumbai")
                        .serviceable(false) // License renewal pending
                        .available(false)
                        .build());

        driverRepository.saveAll(drivers);
        log.info("Seeded {} drivers", drivers.size());
    }
}
