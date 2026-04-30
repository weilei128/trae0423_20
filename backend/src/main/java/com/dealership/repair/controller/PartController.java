package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.Part;
import com.dealership.repair.service.PartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/parts")
@CrossOrigin(origins = "*")
public class PartController {

    @Autowired
    private PartService partService;

    @GetMapping
    public ApiResponse<List<Part>> getAllParts() {
        try {
            List<Part> parts = partService.getAllParts();
            return ApiResponse.success(parts);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Part> getPartById(@PathVariable Long id) {
        try {
            Optional<Part> part = partService.getPartById(id);
            if (part.isPresent()) {
                return ApiResponse.success(part.get());
            } else {
                return ApiResponse.error("配件不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ApiResponse<List<Part>> searchParts(@RequestParam String keyword) {
        try {
            List<Part> parts = partService.searchParts(keyword);
            return ApiResponse.success(parts);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<Part>> getLowStockParts() {
        try {
            List<Part> parts = partService.getLowStockParts();
            return ApiResponse.success(parts);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> getAllCategories() {
        try {
            List<String> categories = partService.getAllCategories();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<Part> createPart(@RequestBody Part part) {
        try {
            Part createdPart = partService.createPart(part);
            return ApiResponse.success("创建成功", createdPart);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Part> updatePart(@PathVariable Long id, @RequestBody Part partDetails) {
        try {
            Part updatedPart = partService.updatePart(id, partDetails);
            return ApiResponse.success("更新成功", updatedPart);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/out-stock")
    public ApiResponse<Part> outStock(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Integer quantity = params.get("quantity") != null ? 
                Integer.valueOf(params.get("quantity").toString()) : null;
            Long workOrderId = params.get("workOrderId") != null ? 
                Long.valueOf(params.get("workOrderId").toString()) : null;
            
            if (quantity == null || quantity <= 0) {
                return ApiResponse.error("出库数量不能为空或小于等于0");
            }
            
            Part part = partService.outStock(id, quantity, workOrderId);
            return ApiResponse.success("出库成功", part);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/quote")
    public ApiResponse<BigDecimal> getQuote(@PathVariable Long id, @RequestParam Integer quantity) {
        try {
            if (quantity == null || quantity <= 0) {
                return ApiResponse.error("数量不能为空或小于等于0");
            }
            BigDecimal quote = partService.getQuote(id, quantity);
            return ApiResponse.success(quote);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePart(@PathVariable Long id) {
        try {
            partService.deletePart(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}