package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.WorkOrder;
import com.dealership.repair.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/qualities")
@CrossOrigin(origins = "*")
public class QualityController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public ApiResponse<List<WorkOrder>> getAllQualities() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingQualityCheck();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getQualityById(@PathVariable Long id) {
        try {
            Optional<WorkOrder> workOrder = workOrderService.getWorkOrderById(id);
            if (workOrder.isPresent()) {
                return ApiResponse.success(workOrder.get());
            } else {
                return ApiResponse.error("质检单不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ApiResponse<List<WorkOrder>> getPendingQualityCheck() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingQualityCheck();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/checklist")
    public ApiResponse<List<Map<String, Object>>> getChecklist(@PathVariable Long id) {
        try {
            List<Map<String, Object>> checklist = new ArrayList<>();
            
            Map<String, Object> item1 = new HashMap<>();
            item1.put("id", 1);
            item1.put("name", "外观检查");
            item1.put("description", "检查车辆外观是否有损伤");
            item1.put("required", true);
            
            Map<String, Object> item2 = new HashMap<>();
            item2.put("id", 2);
            item2.put("name", "发动机检查");
            item2.put("description", "检查发动机运行状态");
            item2.put("required", true);
            
            Map<String, Object> item3 = new HashMap<>();
            item3.put("id", 3);
            item3.put("name", "电气系统检查");
            item3.put("description", "检查灯光、仪表等电气设备");
            item3.put("required", true);
            
            Map<String, Object> item4 = new HashMap<>();
            item4.put("id", 4);
            item4.put("name", "制动系统检查");
            item4.put("description", "检查刹车系统功能");
            item4.put("required", true);
            
            Map<String, Object> item5 = new HashMap<>();
            item5.put("id", 5);
            item5.put("name", "轮胎检查");
            item5.put("description", "检查轮胎磨损和气压");
            item5.put("required", true);
            
            Map<String, Object> item6 = new HashMap<>();
            item6.put("id", 6);
            item6.put("name", "维修项目确认");
            item6.put("description", "确认所有维修项目已完成");
            item6.put("required", true);
            
            checklist.add(item1);
            checklist.add(item2);
            checklist.add(item3);
            checklist.add(item4);
            checklist.add(item5);
            checklist.add(item6);
            
            return ApiResponse.success(checklist);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<WorkOrder> submitQuality(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String result = params.get("result") != null ? 
                params.get("result").toString() : null;
            String remarks = params.get("remarks") != null ? 
                params.get("remarks").toString() : null;
            
            if (result == null || result.isEmpty()) {
                return ApiResponse.error("质检结果不能为空");
            }
            
            WorkOrder workOrder = workOrderService.submitQualityCheck(id, result, remarks);
            return ApiResponse.success("质检提交成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/deliver")
    public ApiResponse<WorkOrder> deliverVehicle(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> params) {
        try {
            String signatureData = params != null && params.get("signatureData") != null ? 
                params.get("signatureData").toString() : "已签字";
            
            WorkOrder workOrder = workOrderService.deliverVehicle(id, signatureData);
            return ApiResponse.success("交车确认成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}