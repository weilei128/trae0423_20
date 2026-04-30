package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.Vehicle;
import com.dealership.repair.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ApiResponse<List<Vehicle>> getAllVehicles() {
        try {
            List<Vehicle> vehicles = vehicleService.getAllVehicles();
            return ApiResponse.success(vehicles);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Vehicle> getVehicleById(@PathVariable Long id) {
        try {
            Optional<Vehicle> vehicle = vehicleService.getVehicleById(id);
            if (vehicle.isPresent()) {
                return ApiResponse.success(vehicle.get());
            } else {
                return ApiResponse.error("车辆不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ApiResponse<List<Vehicle>> searchVehicles(@RequestParam String keyword) {
        try {
            List<Vehicle> vehicles = vehicleService.searchVehicles(keyword);
            return ApiResponse.success(vehicles);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/plate/{plateNumber}")
    public ApiResponse<Vehicle> getVehicleByPlateNumber(@PathVariable String plateNumber) {
        try {
            Optional<Vehicle> vehicle = vehicleService.getVehicleByPlateNumber(plateNumber);
            if (vehicle.isPresent()) {
                return ApiResponse.success(vehicle.get());
            } else {
                return ApiResponse.error("车辆不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/vin/{vin}")
    public ApiResponse<Vehicle> getVehicleByVin(@PathVariable String vin) {
        try {
            Optional<Vehicle> vehicle = vehicleService.getVehicleByVin(vin);
            if (vehicle.isPresent()) {
                return ApiResponse.success(vehicle.get());
            } else {
                return ApiResponse.error("车辆不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
        try {
            Vehicle createdVehicle = vehicleService.createVehicle(vehicle);
            return ApiResponse.success("创建成功", createdVehicle);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Vehicle> updateVehicle(@PathVariable Long id, @RequestBody Vehicle vehicleDetails) {
        try {
            Vehicle updatedVehicle = vehicleService.updateVehicle(id, vehicleDetails);
            return ApiResponse.success("更新成功", updatedVehicle);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteVehicle(@PathVariable Long id) {
        try {
            vehicleService.deleteVehicle(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/owner/{ownerPhone}")
    public ApiResponse<List<Vehicle>> getVehiclesByOwnerPhone(@PathVariable String ownerPhone) {
        try {
            List<Vehicle> vehicles = vehicleService.getVehiclesByOwnerPhone(ownerPhone);
            return ApiResponse.success(vehicles);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{vin}/history")
    public ApiResponse<List<?>> getVehicleHistory(@PathVariable String vin) {
        try {
            return ApiResponse.success("维修历史功能开发中", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}