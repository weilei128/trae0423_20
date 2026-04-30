package com.dealership.repair.entity;

import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "work_orders")
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_order_no", unique = true, nullable = false, length = 50)
    private String workOrderNo;

    @Column(name = "plate_number", nullable = false, length = 20)
    private String plateNumber;

    @Column(name = "vin", length = 50)
    private String vin;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "owner_name", length = 50)
    private String ownerName;

    @Column(name = "owner_phone", length = 20)
    private String ownerPhone;

    @Column(name = "fault_description", columnDefinition = "TEXT")
    private String faultDescription;

    @Column(name = "customer_requirements", columnDefinition = "TEXT")
    private String customerRequirements;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "pending";

    @Column(name = "service_advisor_id")
    private Long serviceAdvisorId;

    @Column(name = "service_advisor_name", length = 50)
    private String serviceAdvisorName;

    @Column(name = "technician_id")
    private Long technicianId;

    @Column(name = "technician_name", length = 50)
    private String technicianName;

    @Column(name = "assigned_time")
    private LocalDateTime assignedTime;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "labor_hours", precision = 5, scale = 1)
    private BigDecimal laborHours;

    @Column(name = "labor_cost", precision = 10, scale = 2)
    private BigDecimal laborCost;

    @Column(name = "parts_cost", precision = 10, scale = 2)
    private BigDecimal partsCost;

    @Column(name = "other_cost", precision = 10, scale = 2)
    private BigDecimal otherCost;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "quality_check_result", length = 20)
    private String qualityCheckResult;

    @Column(name = "quality_check_remarks", columnDefinition = "TEXT")
    private String qualityCheckRemarks;

    @Column(name = "quality_check_time")
    private LocalDateTime qualityCheckTime;

    @Column(name = "delivered_time")
    private LocalDateTime deliveredTime;

    @Column(name = "customer_signature", length = 255)
    private String customerSignature;

    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    @Column(name = "settlement_time")
    private LocalDateTime settlementTime;

    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    @Column(name = "survey_score")
    private Integer surveyScore;

    @Column(name = "survey_satisfaction", length = 20)
    private String surveySatisfaction;

    @Column(name = "survey_comments", columnDefinition = "TEXT")
    private String surveyComments;

    @Column(name = "survey_time")
    private LocalDateTime surveyTime;

    @Column(name = "remarks", columnDefinition = "TEXT")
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
        if (workOrderNo == null || workOrderNo.isEmpty()) {
            workOrderNo = generateWorkOrderNo();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    private String generateWorkOrderNo() {
        return "WO" + System.currentTimeMillis();
    }
}