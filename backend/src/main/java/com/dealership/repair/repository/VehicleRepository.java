package com.dealership.repair.repository;

import com.dealership.repair.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByIsDeletedFalseOrderByCreateTimeDesc();

    Optional<Vehicle> findByIdAndIsDeletedFalse(Long id);

    Optional<Vehicle> findByPlateNumberAndIsDeletedFalse(String plateNumber);

    Optional<Vehicle> findByVinAndIsDeletedFalse(String vin);

    @Query("SELECT v FROM Vehicle v WHERE v.isDeleted = false AND " +
           "(v.plateNumber LIKE %:keyword% OR v.vin LIKE %:keyword% OR " +
           "v.ownerName LIKE %:keyword% OR v.ownerPhone LIKE %:keyword% OR " +
           "v.brand LIKE %:keyword% OR v.model LIKE %:keyword%)")
    List<Vehicle> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT v FROM Vehicle v WHERE v.isDeleted = false AND v.ownerPhone = :ownerPhone")
    List<Vehicle> findByOwnerPhone(@Param("ownerPhone") String ownerPhone);
}