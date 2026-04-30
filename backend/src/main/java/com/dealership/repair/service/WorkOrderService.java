package com.dealership.repair.service;

import com.dealership.repair.entity.Vehicle;
import com.dealership.repair.entity.WorkOrder;
import com.dealership.repair.repository.VehicleRepository;
import com.dealership.repair.repository.WorkOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WorkOrderService {

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    public List<WorkOrder> getAllWorkOrders() {
        return workOrderRepository.findByIsDeletedFalseOrderByCreateTimeDesc();
    }

    public Optional<WorkOrder> getWorkOrderById(Long id) {
        return workOrderRepository.findByIdAndIsDeletedFalse(id);
    }

    public Optional<WorkOrder> getWorkOrderByNo(String workOrderNo) {
        return workOrderRepository.findByWorkOrderNoAndIsDeletedFalse(workOrderNo);
    }

    public List<WorkOrder> getWorkOrdersByStatus(String status) {
        return workOrderRepository.findByStatusAndIsDeletedFalseOrderByCreateTimeDesc(status);
    }

    public List<WorkOrder> getWorkOrdersByTechnicianId(Long technicianId) {
        return workOrderRepository.findByTechnicianIdAndIsDeletedFalseOrderByCreateTimeDesc(technicianId);
    }

    public List<WorkOrder> getWorkOrdersByTechnicianIdForConstruction(Long technicianId) {
        if (technicianId != null) {
            return workOrderRepository.findByTechnicianIdForConstruction(technicianId);
        }
        return workOrderRepository.findAllForConstruction();
    }

    public List<WorkOrder> getAllForConstruction() {
        return workOrderRepository.findAllForConstruction();
    }

    public List<WorkOrder> searchWorkOrders(String keyword) {
        return workOrderRepository.searchByKeyword(keyword);
    }

    public List<WorkOrder> getPendingAssign() {
        return workOrderRepository.findPendingAssign();
    }

    public List<WorkOrder> getPendingAccept() {
        return workOrderRepository.findPendingAccept();
    }

    public List<WorkOrder> getInProgress() {
        return workOrderRepository.findInProgress();
    }

    public List<WorkOrder> getPendingQualityCheck() {
        return workOrderRepository.findPendingQualityCheck();
    }

    public List<WorkOrder> getPendingSettlement() {
        return workOrderRepository.findPendingSettlement();
    }

    public List<WorkOrder> getPendingSurvey() {
        return workOrderRepository.findPendingSurvey();
    }

    public List<WorkOrder> getRepairHistoryByVin(String vin) {
        return workOrderRepository.findByVin(vin);
    }

    @Transactional
    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        if (workOrder.getWorkOrderNo() == null || workOrder.getWorkOrderNo().isEmpty()) {
            workOrder.setWorkOrderNo(generateWorkOrderNo());
        }
        workOrder.setStatus("pending");
        
        if (workOrder.getPlateNumber() != null && !workOrder.getPlateNumber().isEmpty()) {
            Optional<Vehicle> vehicleOptional = vehicleRepository.findByPlateNumberAndIsDeletedFalse(workOrder.getPlateNumber());
            if (vehicleOptional.isPresent()) {
                Vehicle vehicle = vehicleOptional.get();
                if (workOrder.getOwnerName() == null || workOrder.getOwnerName().isEmpty()) {
                    workOrder.setOwnerName(vehicle.getOwnerName());
                }
                if (workOrder.getOwnerPhone() == null || workOrder.getOwnerPhone().isEmpty()) {
                    workOrder.setOwnerPhone(vehicle.getOwnerPhone());
                }
                if (workOrder.getVin() == null || workOrder.getVin().isEmpty()) {
                    workOrder.setVin(vehicle.getVin());
                }
                if (workOrder.getVehicleId() == null) {
                    workOrder.setVehicleId(vehicle.getId());
                }
            }
        }
        
        if (workOrder.getVin() != null && !workOrder.getVin().isEmpty() && 
            (workOrder.getOwnerName() == null || workOrder.getOwnerName().isEmpty())) {
            Optional<Vehicle> vehicleOptional = vehicleRepository.findByVinAndIsDeletedFalse(workOrder.getVin());
            if (vehicleOptional.isPresent()) {
                Vehicle vehicle = vehicleOptional.get();
                if (workOrder.getOwnerName() == null || workOrder.getOwnerName().isEmpty()) {
                    workOrder.setOwnerName(vehicle.getOwnerName());
                }
                if (workOrder.getOwnerPhone() == null || workOrder.getOwnerPhone().isEmpty()) {
                    workOrder.setOwnerPhone(vehicle.getOwnerPhone());
                }
                if (workOrder.getVehicleId() == null) {
                    workOrder.setVehicleId(vehicle.getId());
                }
            }
        }
        
        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder updateWorkOrder(Long id, WorkOrder workOrderDetails) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();

        if (workOrderDetails.getPlateNumber() != null) {
            workOrder.setPlateNumber(workOrderDetails.getPlateNumber());
        }
        if (workOrderDetails.getVin() != null) {
            workOrder.setVin(workOrderDetails.getVin());
        }
        if (workOrderDetails.getVehicleId() != null) {
            workOrder.setVehicleId(workOrderDetails.getVehicleId());
        }
        if (workOrderDetails.getOwnerName() != null) {
            workOrder.setOwnerName(workOrderDetails.getOwnerName());
        }
        if (workOrderDetails.getOwnerPhone() != null) {
            workOrder.setOwnerPhone(workOrderDetails.getOwnerPhone());
        }
        if (workOrderDetails.getFaultDescription() != null) {
            workOrder.setFaultDescription(workOrderDetails.getFaultDescription());
        }
        if (workOrderDetails.getCustomerRequirements() != null) {
            workOrder.setCustomerRequirements(workOrderDetails.getCustomerRequirements());
        }
        if (workOrderDetails.getEstimatedCost() != null) {
            workOrder.setEstimatedCost(workOrderDetails.getEstimatedCost());
        }
        if (workOrderDetails.getRemarks() != null) {
            workOrder.setRemarks(workOrderDetails.getRemarks());
        }

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder assignTechnician(Long id, Long technicianId, String technicianName) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        if (!"pending".equals(workOrder.getStatus())) {
            throw new RuntimeException("工单状态不允许派工");
        }

        workOrder.setTechnicianId(technicianId);
        workOrder.setTechnicianName(technicianName);
        workOrder.setAssignedTime(LocalDateTime.now());
        workOrder.setStatus("assigned");

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder acceptWorkOrder(Long id) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        if (!"assigned".equals(workOrder.getStatus())) {
            throw new RuntimeException("工单状态不允许接单");
        }

        workOrder.setStartTime(LocalDateTime.now());
        workOrder.setStatus("in_progress");

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder completeWorkOrder(Long id, String remarks) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        if (!"in_progress".equals(workOrder.getStatus())) {
            throw new RuntimeException("工单状态不允许完工");
        }

        workOrder.setEndTime(LocalDateTime.now());
        workOrder.setStatus("completed");
        if (remarks != null && !remarks.isEmpty()) {
            workOrder.setRemarks(workOrder.getRemarks() == null ? remarks : workOrder.getRemarks() + "\n" + remarks);
        }

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder submitQualityCheck(Long id, String result, String remarks) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        if (!"completed".equals(workOrder.getStatus())) {
            throw new RuntimeException("工单状态不允许质检");
        }

        workOrder.setQualityCheckResult(result);
        workOrder.setQualityCheckRemarks(remarks);
        workOrder.setQualityCheckTime(LocalDateTime.now());
        workOrder.setStatus("quality_check");

        if ("合格".equals(result)) {
            workOrder.setStatus("quality_check");
        } else {
            workOrder.setStatus("in_progress");
        }

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder deliverVehicle(Long id, String signature) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        if (!"quality_check".equals(workOrder.getStatus()) && !"合格".equals(workOrder.getQualityCheckResult())) {
            throw new RuntimeException("工单状态不允许交车");
        }

        workOrder.setCustomerSignature(signature);
        workOrder.setDeliveredTime(LocalDateTime.now());
        workOrder.setStatus("delivered");

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public void deleteWorkOrder(Long id) {
        Optional<WorkOrder> workOrderOptional = workOrderRepository.findByIdAndIsDeletedFalse(id);
        if (!workOrderOptional.isPresent()) {
            throw new RuntimeException("工单不存在");
        }

        WorkOrder workOrder = workOrderOptional.get();
        workOrder.setIsDeleted(true);
        workOrderRepository.save(workOrder);
    }

    private String generateWorkOrderNo() {
        return "WO" + System.currentTimeMillis();
    }
}