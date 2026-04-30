package com.dealership.repair.service;

import com.dealership.repair.entity.Part;
import com.dealership.repair.repository.PartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PartService {

    @Autowired
    private PartRepository partRepository;

    public List<Part> getAllParts() {
        return partRepository.findByIsDeletedFalseOrderByCreateTimeDesc();
    }

    public Optional<Part> getPartById(Long id) {
        return partRepository.findByIdAndIsDeletedFalse(id);
    }

    public Optional<Part> getPartByCode(String partCode) {
        return partRepository.findByPartCodeAndIsDeletedFalse(partCode);
    }

    public List<Part> getPartsByCategory(String category) {
        return partRepository.findByCategoryAndIsDeletedFalseOrderByCreateTimeDesc(category);
    }

    public List<Part> searchParts(String keyword) {
        return partRepository.searchByKeyword(keyword);
    }

    public List<Part> getLowStockParts() {
        return partRepository.findLowStock();
    }

    public List<Part> getOutOfStockParts() {
        return partRepository.findOutOfStock();
    }

    public List<String> getAllCategories() {
        return partRepository.findAllCategories();
    }

    @Transactional
    public Part createPart(Part part) {
        Optional<Part> existingPart = partRepository.findByPartCodeAndIsDeletedFalse(part.getPartCode());
        if (existingPart.isPresent()) {
            throw new RuntimeException("配件编码已存在");
        }
        return partRepository.save(part);
    }

    @Transactional
    public Part updatePart(Long id, Part partDetails) {
        Optional<Part> partOptional = partRepository.findByIdAndIsDeletedFalse(id);
        if (!partOptional.isPresent()) {
            throw new RuntimeException("配件不存在");
        }

        Part part = partOptional.get();

        if (!part.getPartCode().equals(partDetails.getPartCode())) {
            Optional<Part> existingPart = partRepository.findByPartCodeAndIsDeletedFalse(partDetails.getPartCode());
            if (existingPart.isPresent() && !existingPart.get().getId().equals(id)) {
                throw new RuntimeException("配件编码已存在");
            }
        }

        part.setPartCode(partDetails.getPartCode());
        part.setPartName(partDetails.getPartName());
        part.setSpecification(partDetails.getSpecification());
        part.setBrand(partDetails.getBrand());
        part.setUnit(partDetails.getUnit());
        part.setUnitPrice(partDetails.getUnitPrice());
        part.setCostPrice(partDetails.getCostPrice());
        part.setStockQuantity(partDetails.getStockQuantity());
        part.setSafetyStock(partDetails.getSafetyStock());
        part.setMaxStock(partDetails.getMaxStock());
        part.setLocation(partDetails.getLocation());
        part.setSupplierId(partDetails.getSupplierId());
        part.setSupplierName(partDetails.getSupplierName());
        part.setCategory(partDetails.getCategory());
        part.setIsActive(partDetails.getIsActive());
        part.setRemarks(partDetails.getRemarks());

        return partRepository.save(part);
    }

    @Transactional
    public Part outStock(Long id, Integer quantity, Long workOrderId) {
        Optional<Part> partOptional = partRepository.findByIdAndIsDeletedFalse(id);
        if (!partOptional.isPresent()) {
            throw new RuntimeException("配件不存在");
        }

        Part part = partOptional.get();
        if (part.getStockQuantity() < quantity) {
            throw new RuntimeException("库存不足");
        }

        part.setStockQuantity(part.getStockQuantity() - quantity);
        return partRepository.save(part);
    }

    @Transactional
    public Part inStock(Long id, Integer quantity) {
        Optional<Part> partOptional = partRepository.findByIdAndIsDeletedFalse(id);
        if (!partOptional.isPresent()) {
            throw new RuntimeException("配件不存在");
        }

        Part part = partOptional.get();
        part.setStockQuantity(part.getStockQuantity() + quantity);
        return partRepository.save(part);
    }

    public BigDecimal getQuote(Long id, Integer quantity) {
        Optional<Part> partOptional = partRepository.findByIdAndIsDeletedFalse(id);
        if (!partOptional.isPresent()) {
            throw new RuntimeException("配件不存在");
        }

        Part part = partOptional.get();
        return part.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }

    @Transactional
    public void deletePart(Long id) {
        Optional<Part> partOptional = partRepository.findByIdAndIsDeletedFalse(id);
        if (!partOptional.isPresent()) {
            throw new RuntimeException("配件不存在");
        }

        Part part = partOptional.get();
        part.setIsDeleted(true);
        partRepository.save(part);
    }
}