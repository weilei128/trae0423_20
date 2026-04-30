package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.WorkOrder;
import com.dealership.repair.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/constructions")
@CrossOrigin(origins = "*")
public class ConstructionController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public ApiResponse<List<WorkOrder>> getAllConstructions(
            @RequestParam(required = false) Long technicianId) {
        try {
            List<WorkOrder> workOrders;
            if (technicianId != null) {
                workOrders = workOrderService.getWorkOrdersByTechnicianIdForConstruction(technicianId);
            } else {
                workOrders = workOrderService.getAllForConstruction();
            }
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getConstructionById(@PathVariable Long id) {
        try {
            Optional<WorkOrder> workOrder = workOrderService.getWorkOrderById(id);
            if (workOrder.isPresent()) {
                return ApiResponse.success(workOrder.get());
            } else {
                return ApiResponse.error("施工单不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ApiResponse<List<WorkOrder>> getPendingAccept() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingAccept();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/in-progress")
    public ApiResponse<List<WorkOrder>> getInProgress() {
        try {
            List<WorkOrder> workOrders = workOrderService.getInProgress();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/accept")
    public ApiResponse<WorkOrder> acceptWorkOrder(@PathVariable Long id) {
        try {
            WorkOrder workOrder = workOrderService.acceptWorkOrder(id);
            return ApiResponse.success("接单成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/record-hours")
    public ApiResponse<WorkOrder> recordHours(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Double hours = params.get("hours") != null ? 
                Double.valueOf(params.get("hours").toString()) : null;
            String description = params.get("description") != null ? 
                params.get("description").toString() : null;
            
            if (hours == null || hours <= 0) {
                return ApiResponse.error("工时不能为空或小于等于0");
            }
            
            Optional<WorkOrder> workOrderOptional = workOrderService.getWorkOrderById(id);
            if (!workOrderOptional.isPresent()) {
                return ApiResponse.error("工单不存在");
            }
            
            WorkOrder workOrder = workOrderOptional.get();
            if (!"in_progress".equals(workOrder.getStatus())) {
                return ApiResponse.error("工单状态不允许记录工时");
            }
            
            java.math.BigDecimal currentHours = workOrder.getLaborHours();
            if (currentHours == null) {
                currentHours = java.math.BigDecimal.ZERO;
            }
            workOrder.setLaborHours(currentHours.add(java.math.BigDecimal.valueOf(hours)));
            
            if (description != null && !description.isEmpty()) {
                String remarks = workOrder.getRemarks();
                workOrder.setRemarks(remarks == null ? description : remarks + "\n" + description);
            }
            
            return ApiResponse.success("工时记录成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<WorkOrder> completeWorkOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> params) {
        try {
            String remarks = params != null && params.get("remarks") != null ? 
                params.get("remarks").toString() : null;
            
            WorkOrder workOrder = workOrderService.completeWorkOrder(id, remarks);
            return ApiResponse.success("完工确认成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/technician/{technicianId}")
    public ApiResponse<List<WorkOrder>> getByTechnicianId(@PathVariable Long technicianId) {
        try {
            List<WorkOrder> workOrders = workOrderService.getWorkOrdersByTechnicianId(technicianId);
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}