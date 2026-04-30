package com.dealership.repair.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_number", unique = true, nullable = false, length = 20)
    private String plateNumber;

    @Column(name = "vin", unique = true, nullable = false, length = 50)
    private String vin;

    @Column(name = "brand", nullable = false, length = 50)
    private String brand;

    @Column(name = "model", nullable = false, length = 100)
    private String model;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "owner_name", nullable = false, length = 50)
    private String ownerName;

    @Column(name = "owner_phone", nullable = false, length = 20)
    private String ownerPhone;

    @Column(name = "owner_id_card", length = 50)
    private String ownerIdCard;

    @Column(name = "owner_address", length = 200)
    private String ownerAddress;

    @Column(name = "engine_number", length = 50)
    private String engineNumber;

    @Column(name = "registration_date")
    private LocalDateTime registrationDate;

    @Column(name = "insurance_company", length = 50)
    private String insuranceCompany;

    @Column(name = "insurance_expire_date")
    private LocalDateTime insuranceExpireDate;

    @Column(name = "last_maintenance_date")
    private LocalDateTime lastMaintenanceDate;

    @Column(name = "mileage")
    private Integer mileage;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}