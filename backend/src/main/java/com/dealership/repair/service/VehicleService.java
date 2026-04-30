package com.dealership.repair.service;

import com.dealership.repair.entity.Vehicle;
import com.dealership.repair.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findByIsDeletedFalseOrderByCreateTimeDesc();
    }

    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findByIdAndIsDeletedFalse(id);
    }

    public Optional<Vehicle> getVehicleByPlateNumber(String plateNumber) {
        return vehicleRepository.findByPlateNumberAndIsDeletedFalse(plateNumber);
    }

    public Optional<Vehicle> getVehicleByVin(String vin) {
        return vehicleRepository.findByVinAndIsDeletedFalse(vin);
    }

    public List<Vehicle> searchVehicles(String keyword) {
        return vehicleRepository.searchByKeyword(keyword);
    }

    @Transactional
    public Vehicle createVehicle(Vehicle vehicle) {
        Optional<Vehicle> existingByPlate = vehicleRepository.findByPlateNumberAndIsDeletedFalse(vehicle.getPlateNumber());
        if (existingByPlate.isPresent()) {
            throw new RuntimeException("车牌号已存在");
        }

        Optional<Vehicle> existingByVin = vehicleRepository.findByVinAndIsDeletedFalse(vehicle.getVin());
        if (existingByVin.isPresent()) {
            throw new RuntimeException("VIN码已存在");
        }

        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle updateVehicle(Long id, Vehicle vehicleDetails) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findByIdAndIsDeletedFalse(id);
        if (!vehicleOptional.isPresent()) {
            throw new RuntimeException("车辆不存在");
        }

        Vehicle vehicle = vehicleOptional.get();

        if (!vehicle.getPlateNumber().equals(vehicleDetails.getPlateNumber())) {
            Optional<Vehicle> existingByPlate = vehicleRepository.findByPlateNumberAndIsDeletedFalse(vehicleDetails.getPlateNumber());
            if (existingByPlate.isPresent() && !existingByPlate.get().getId().equals(id)) {
                throw new RuntimeException("车牌号已存在");
            }
        }

        if (!vehicle.getVin().equals(vehicleDetails.getVin())) {
            Optional<Vehicle> existingByVin = vehicleRepository.findByVinAndIsDeletedFalse(vehicleDetails.getVin());
            if (existingByVin.isPresent() && !existingByVin.get().getId().equals(id)) {
                throw new RuntimeException("VIN码已存在");
            }
        }

        vehicle.setPlateNumber(vehicleDetails.getPlateNumber());
        vehicle.setVin(vehicleDetails.getVin());
        vehicle.setBrand(vehicleDetails.getBrand());
        vehicle.setModel(vehicleDetails.getModel());
        vehicle.setColor(vehicleDetails.getColor());
        vehicle.setOwnerName(vehicleDetails.getOwnerName());
        vehicle.setOwnerPhone(vehicleDetails.getOwnerPhone());
        vehicle.setOwnerIdCard(vehicleDetails.getOwnerIdCard());
        vehicle.setOwnerAddress(vehicleDetails.getOwnerAddress());
        vehicle.setEngineNumber(vehicleDetails.getEngineNumber());
        vehicle.setRegistrationDate(vehicleDetails.getRegistrationDate());
        vehicle.setInsuranceCompany(vehicleDetails.getInsuranceCompany());
        vehicle.setInsuranceExpireDate(vehicleDetails.getInsuranceExpireDate());
        vehicle.setLastMaintenanceDate(vehicleDetails.getLastMaintenanceDate());
        vehicle.setMileage(vehicleDetails.getMileage());
        vehicle.setRemarks(vehicleDetails.getRemarks());

        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public void deleteVehicle(Long id) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findByIdAndIsDeletedFalse(id);
        if (!vehicleOptional.isPresent()) {
            throw new RuntimeException("车辆不存在");
        }

        Vehicle vehicle = vehicleOptional.get();
        vehicle.setIsDeleted(true);
        vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getVehiclesByOwnerPhone(String ownerPhone) {
        return vehicleRepository.findByOwnerPhone(ownerPhone);
    }
}