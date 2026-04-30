package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.WorkOrder;
import com.dealership.repair.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/settlements")
@CrossOrigin(origins = "*")
public class SettlementController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public ApiResponse<List<WorkOrder>> getAllSettlements() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingSettlement();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getSettlementById(@PathVariable Long id) {
        try {
            Optional<WorkOrder> workOrder = workOrderService.getWorkOrderById(id);
            if (workOrder.isPresent()) {
                return ApiResponse.success(workOrder.get());
            } else {
                return ApiResponse.error("结算单不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ApiResponse<List<WorkOrder>> getPendingSettlement() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingSettlement();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/calculate")
    public ApiResponse<Map<String, Object>> calculateSettlement(@RequestParam Long workOrderId) {
        try {
            Optional<WorkOrder> workOrderOptional = workOrderService.getWorkOrderById(workOrderId);
            if (!workOrderOptional.isPresent()) {
                return ApiResponse.error("工单不存在");
            }

            WorkOrder workOrder = workOrderOptional.get();
            
            Map<String, Object> result = new HashMap<>();
            result.put("workOrderNo", workOrder.getWorkOrderNo());
            result.put("plateNumber", workOrder.getPlateNumber());
            result.put("ownerName", workOrder.getOwnerName());
            
            BigDecimal laborHours = workOrder.getLaborHours() != null ? workOrder.getLaborHours() : BigDecimal.ZERO;
            BigDecimal laborCost = workOrder.getLaborCost() != null ? workOrder.getLaborCost() : 
                laborHours.multiply(new BigDecimal("100"));
            BigDecimal partsCost = workOrder.getPartsCost() != null ? workOrder.getPartsCost() : BigDecimal.ZERO;
            BigDecimal otherCost = workOrder.getOtherCost() != null ? workOrder.getOtherCost() : BigDecimal.ZERO;
            BigDecimal discountAmount = workOrder.getDiscountAmount() != null ? workOrder.getDiscountAmount() : BigDecimal.ZERO;
            
            BigDecimal totalAmount = laborCost.add(partsCost).add(otherCost).subtract(discountAmount);
            
            result.put("laborHours", laborHours);
            result.put("laborCost", laborCost);
            result.put("partsCost", partsCost);
            result.put("otherCost", otherCost);
            result.put("discountAmount", discountAmount);
            result.put("totalAmount", totalAmount);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    @Transactional
    public ApiResponse<WorkOrder> createSettlement(@RequestBody Map<String, Object> params) {
        try {
            Long workOrderId = params.get("workOrderId") != null ? 
                Long.valueOf(params.get("workOrderId").toString()) : null;
            
            if (workOrderId == null) {
                return ApiResponse.error("工单ID不能为空");
            }
            
            Optional<WorkOrder> workOrderOptional = workOrderService.getWorkOrderById(workOrderId);
            if (!workOrderOptional.isPresent()) {
                return ApiResponse.error("工单不存在");
            }
            
            WorkOrder workOrder = workOrderOptional.get();
            
            if (params.get("laborCost") != null) {
                workOrder.setLaborCost(new BigDecimal(params.get("laborCost").toString()));
            }
            if (params.get("partsCost") != null) {
                workOrder.setPartsCost(new BigDecimal(params.get("partsCost").toString()));
            }
            if (params.get("otherCost") != null) {
                workOrder.setOtherCost(new BigDecimal(params.get("otherCost").toString()));
            }
            if (params.get("discountAmount") != null) {
                workOrder.setDiscountAmount(new BigDecimal(params.get("discountAmount").toString()));
            }
            if (params.get("totalAmount") != null) {
                workOrder.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
            }
            
            return ApiResponse.success("结算创建成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/confirm")
    @Transactional
    public ApiResponse<WorkOrder> confirmPayment(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Optional<WorkOrder> workOrderOptional = workOrderService.getWorkOrderById(id);
            if (!workOrderOptional.isPresent()) {
                return ApiResponse.error("工单不存在");
            }
            
            WorkOrder workOrder = workOrderOptional.get();
            
            if (!"delivered".equals(workOrder.getStatus())) {
                return ApiResponse.error("工单状态不允许结算");
            }
            
            String paymentMethod = params.get("paymentMethod") != null ? 
                params.get("paymentMethod").toString() : "现金";
            
            workOrder.setPaymentMethod(paymentMethod);
            workOrder.setSettlementTime(LocalDateTime.now());
            workOrder.setStatus("settled");
            
            if (workOrder.getTotalAmount() == null) {
                BigDecimal laborCost = workOrder.getLaborCost() != null ? workOrder.getLaborCost() : BigDecimal.ZERO;
                BigDecimal partsCost = workOrder.getPartsCost() != null ? workOrder.getPartsCost() : BigDecimal.ZERO;
                BigDecimal otherCost = workOrder.getOtherCost() != null ? workOrder.getOtherCost() : BigDecimal.ZERO;
                BigDecimal discountAmount = workOrder.getDiscountAmount() != null ? workOrder.getDiscountAmount() : BigDecimal.ZERO;
                workOrder.setTotalAmount(laborCost.add(partsCost).add(otherCost).subtract(discountAmount));
            }
            
            return ApiResponse.success("收费确认成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/invoice")
    @Transactional
    public ApiResponse<WorkOrder> createInvoice(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Optional<WorkOrder> workOrderOptional = workOrderService.getWorkOrderById(id);
            if (!workOrderOptional.isPresent()) {
                return ApiResponse.error("工单不存在");
            }
            
            WorkOrder workOrder = workOrderOptional.get();
            
            if (!"settled".equals(workOrder.getStatus())) {
                return ApiResponse.error("工单状态不允许开票");
            }
            
            String invoiceNo = "INV" + System.currentTimeMillis();
            workOrder.setInvoiceNo(invoiceNo);
            
            return ApiResponse.success("开票成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}