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
@RequestMapping("/api/receptions")
@CrossOrigin(origins = "*")
public class ReceptionController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public ApiResponse<List<WorkOrder>> getAllWorkOrders() {
        try {
            List<WorkOrder> workOrders = workOrderService.getAllWorkOrders();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getWorkOrderById(@PathVariable Long id) {
        try {
            Optional<WorkOrder> workOrder = workOrderService.getWorkOrderById(id);
            if (workOrder.isPresent()) {
                return ApiResponse.success(workOrder.get());
            } else {
                return ApiResponse.error("工单不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ApiResponse<List<WorkOrder>> searchWorkOrders(@RequestParam String keyword) {
        try {
            List<WorkOrder> workOrders = workOrderService.searchWorkOrders(keyword);
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ApiResponse<List<WorkOrder>> getPendingAssign() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingAssign();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<WorkOrder> createWorkOrder(@RequestBody WorkOrder workOrder) {
        try {
            WorkOrder createdWorkOrder = workOrderService.createWorkOrder(workOrder);
            return ApiResponse.success("创建成功", createdWorkOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkOrder> updateWorkOrder(@PathVariable Long id, @RequestBody WorkOrder workOrderDetails) {
        try {
            WorkOrder updatedWorkOrder = workOrderService.updateWorkOrder(id, workOrderDetails);
            return ApiResponse.success("更新成功", updatedWorkOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/assign")
    public ApiResponse<WorkOrder> assignTechnician(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Long technicianId = params.get("technicianId") != null ? 
                Long.valueOf(params.get("technicianId").toString()) : null;
            String technicianName = params.get("technicianName") != null ? 
                params.get("technicianName").toString() : null;
            
            if (technicianId == null) {
                return ApiResponse.error("技师ID不能为空");
            }
            
            WorkOrder workOrder = workOrderService.assignTechnician(id, technicianId, technicianName);
            return ApiResponse.success("派工成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteWorkOrder(@PathVariable Long id) {
        try {
            workOrderService.deleteWorkOrder(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}