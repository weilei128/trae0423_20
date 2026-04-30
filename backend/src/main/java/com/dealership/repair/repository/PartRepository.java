package com.dealership.repair.repository;

import com.dealership.repair.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartRepository extends JpaRepository<Part, Long> {

    List<Part> findByIsDeletedFalseOrderByCreateTimeDesc();

    Optional<Part> findByIdAndIsDeletedFalse(Long id);

    Optional<Part> findByPartCodeAndIsDeletedFalse(String partCode);

    List<Part> findByCategoryAndIsDeletedFalseOrderByCreateTimeDesc(String category);

    List<Part> findByIsActiveAndIsDeletedFalseOrderByCreateTimeDesc(Boolean isActive);

    @Query("SELECT p FROM Part p WHERE p.isDeleted = false AND " +
           "(p.partCode LIKE %:keyword% OR p.partName LIKE %:keyword% OR " +
           "p.specification LIKE %:keyword% OR p.brand LIKE %:keyword% OR " +
           "p.category LIKE %:keyword%)")
    List<Part> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT p FROM Part p WHERE p.isDeleted = false AND p.stockQuantity < p.safetyStock")
    List<Part> findLowStock();

    @Query("SELECT p FROM Part p WHERE p.isDeleted = false AND p.stockQuantity = 0")
    List<Part> findOutOfStock();

    @Query("SELECT p FROM Part p WHERE p.isDeleted = false AND p.category = :category")
    List<Part> findByCategory(@Param("category") String category);

    @Query("SELECT DISTINCT p.category FROM Part p WHERE p.isDeleted = false")
    List<String> findAllCategories();
}