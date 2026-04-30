package com.dealership.repair.controller;

import com.dealership.repair.common.ApiResponse;
import com.dealership.repair.entity.WorkOrder;
import com.dealership.repair.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/surveys")
@CrossOrigin(origins = "*")
public class SurveyController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public ApiResponse<List<WorkOrder>> getAllSurveys() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingSurvey();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getSurveyById(@PathVariable Long id) {
        try {
            Optional<WorkOrder> workOrder = workOrderService.getWorkOrderById(id);
            if (workOrder.isPresent()) {
                return ApiResponse.success(workOrder.get());
            } else {
                return ApiResponse.error("回访记录不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ApiResponse<List<WorkOrder>> getPendingSurvey() {
        try {
            List<WorkOrder> workOrders = workOrderService.getPendingSurvey();
            return ApiResponse.success(workOrders);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/questionnaire")
    public ApiResponse<List<Map<String, Object>>> getQuestionnaire() {
        try {
            List<Map<String, Object>> questions = new ArrayList<>();
            
            Map<String, Object> q1 = new HashMap<>();
            q1.put("id", 1);
            q1.put("question", "您对本次维修服务的整体满意度如何？");
            q1.put("type", "rating");
            q1.put("maxScore", 5);
            q1.put("required", true);
            
            Map<String, Object> q2 = new HashMap<>();
            q2.put("id", 2);
            q2.put("question", "您对服务顾问的接待服务是否满意？");
            q2.put("type", "choice");
            q2.put("options", new String[]{"非常满意", "满意", "一般", "不满意", "非常不满意"});
            q2.put("required", true);
            
            Map<String, Object> q3 = new HashMap<>();
            q3.put("id", 3);
            q3.put("question", "您对维修技师的技术水平是否满意？");
            q3.put("type", "choice");
            q3.put("options", new String[]{"非常满意", "满意", "一般", "不满意", "非常不满意"});
            q3.put("required", true);
            
            Map<String, Object> q4 = new HashMap<>();
            q4.put("id", 4);
            q4.put("question", "您对维修价格是否满意？");
            q4.put("type", "choice");
            q4.put("options", new String[]{"非常满意", "满意", "一般", "不满意", "非常不满意"});
            q4.put("required", true);
            
            Map<String, Object> q5 = new HashMap<>();
            q5.put("id", 5);
            q5.put("question", "您对维修时间是否满意？");
            q5.put("type", "choice");
            q5.put("options", new String[]{"非常满意", "满意", "一般", "不满意", "非常不满意"});
            q5.put("required", true);
            
            Map<String, Object> q6 = new HashMap<>();
            q6.put("id", 6);
            q6.put("question", "您有其他建议或意见吗？");
            q6.put("type", "text");
            q6.put("required", false);
            
            questions.add(q1);
            questions.add(q2);
            questions.add(q3);
            questions.add(q4);
            questions.add(q5);
            questions.add(q6);
            
            return ApiResponse.success(questions);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    @Transactional
    public ApiResponse<WorkOrder> submitSurvey(@RequestBody Map<String, Object> params) {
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
            
            if (!"settled".equals(workOrder.getStatus())) {
                return ApiResponse.error("工单状态不允许提交回访");
            }
            
            if (params.get("score") != null) {
                workOrder.setSurveyScore(Integer.valueOf(params.get("score").toString()));
            }
            
            if (params.get("satisfaction") != null) {
                workOrder.setSurveySatisfaction(params.get("satisfaction").toString());
            } else if (params.get("score") != null) {
                int score = Integer.parseInt(params.get("score").toString());
                String satisfaction = score >= 4 ? "满意" : (score >= 3 ? "一般" : "不满意");
                workOrder.setSurveySatisfaction(satisfaction);
            }
            
            if (params.get("comments") != null) {
                workOrder.setSurveyComments(params.get("comments").toString());
            }
            
            workOrder.setSurveyTime(LocalDateTime.now());
            
            return ApiResponse.success("回访提交成功", workOrder);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/negative")
    public ApiResponse<List<WorkOrder>> getNegativeReviews() {
        try {
            List<WorkOrder> allSurveys = workOrderService.getPendingSurvey();
            List<WorkOrder> negativeReviews = new ArrayList<>();
            
            for (WorkOrder workOrder : allSurveys) {
                if (workOrder.getSurveyScore() != null && workOrder.getSurveyScore() <= 2) {
                    negativeReviews.add(workOrder);
                }
                if ("不满意".equals(workOrder.getSurveySatisfaction()) || 
                    "非常不满意".equals(workOrder.getSurveySatisfaction())) {
                    if (!negativeReviews.contains(workOrder)) {
                        negativeReviews.add(workOrder);
                    }
                }
            }
            
            return ApiResponse.success(negativeReviews);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getStatistics() {
        try {
            List<WorkOrder> allSurveys = workOrderService.getPendingSurvey();
            
            int total = 0;
            int totalScore = 0;
            int satisfied = 0;
            int neutral = 0;
            int dissatisfied = 0;
            
            for (WorkOrder workOrder : allSurveys) {
                if (workOrder.getSurveyScore() != null) {
                    total++;
                    totalScore += workOrder.getSurveyScore();
                    
                    if (workOrder.getSurveyScore() >= 4) {
                        satisfied++;
                    } else if (workOrder.getSurveyScore() == 3) {
                        neutral++;
                    } else {
                        dissatisfied++;
                    }
                }
            }
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalSurveys", total);
            statistics.put("averageScore", total > 0 ? (double) totalScore / total : 0);
            statistics.put("satisfiedCount", satisfied);
            statistics.put("neutralCount", neutral);
            statistics.put("dissatisfiedCount", dissatisfied);
            statistics.put("satisfactionRate", total > 0 ? (double) satisfied / total : 0);
            
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}