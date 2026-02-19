package com.carrentz.vehicle.entity;

import com.carrentz.vehicle.enums.VehicleTypeEnums;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleTypeEnums vehicleType;

    @Column(unique = true, nullable = false)
    private String numberPlate;

    // --- RENAMED: isServiceable -> serviceable ---
    @Column(nullable = false)
    private Boolean serviceable = true;

    // --- RENAMED: isAvailable -> available ---
    @Column(nullable = false)
    private Boolean available = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}