package com.dealership.repair.repository;

import com.dealership.repair.entity.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findByIsDeletedFalseOrderByCreateTimeDesc();

    Optional<WorkOrder> findByIdAndIsDeletedFalse(Long id);

    Optional<WorkOrder> findByWorkOrderNoAndIsDeletedFalse(String workOrderNo);

    List<WorkOrder> findByStatusAndIsDeletedFalseOrderByCreateTimeDesc(String status);

    List<WorkOrder> findByTechnicianIdAndIsDeletedFalseOrderByCreateTimeDesc(Long technicianId);

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.technicianId = :technicianId AND w.status IN ('assigned', 'in_progress', 'completed') ORDER BY w.createTime DESC")
    List<WorkOrder> findByTechnicianIdForConstruction(@Param("technicianId") Long technicianId);

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.technicianId = :technicianId AND w.status = 'assigned' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingAcceptByTechnicianId(@Param("technicianId") Long technicianId);

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status IN ('assigned', 'in_progress', 'completed') ORDER BY w.createTime DESC")
    List<WorkOrder> findAllForConstruction();

    List<WorkOrder> findByPlateNumberAndIsDeletedFalseOrderByCreateTimeDesc(String plateNumber);

    List<WorkOrder> findByVinAndIsDeletedFalseOrderByCreateTimeDesc(String vin);

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND " +
           "(w.workOrderNo LIKE %:keyword% OR w.plateNumber LIKE %:keyword% OR " +
           "w.vin LIKE %:keyword% OR w.ownerName LIKE %:keyword% OR " +
           "w.ownerPhone LIKE %:keyword% OR w.faultDescription LIKE %:keyword%)")
    List<WorkOrder> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'pending' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingAssign();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'assigned' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingAccept();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'in_progress' ORDER BY w.createTime DESC")
    List<WorkOrder> findInProgress();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'completed' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingQualityCheck();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'quality_check' ORDER BY w.createTime DESC")
    List<WorkOrder> findQualityCheckInProgress();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'delivered' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingSettlement();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.status = 'settled' ORDER BY w.createTime DESC")
    List<WorkOrder> findSettled();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.surveyScore IS NOT NULL ORDER BY w.createTime DESC")
    List<WorkOrder> findSurveyed();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.surveyScore IS NULL AND w.status = 'settled' ORDER BY w.createTime DESC")
    List<WorkOrder> findPendingSurvey();

    @Query("SELECT w FROM WorkOrder w WHERE w.isDeleted = false AND w.vin = :vin ORDER BY w.createTime DESC")
    List<WorkOrder> findByVin(@Param("vin") String vin);
}