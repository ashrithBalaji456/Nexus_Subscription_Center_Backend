package com.example.subscription.controller;

import com.example.subscription.dto.DashboardResponse;
import com.example.subscription.dto.SubscriptionResponse;
import com.example.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final SubscriptionService service;

    @GetMapping({"/api/dashboard", "/dashboard"})
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(service.getDashboardData());
    }

    @GetMapping({"/api/statistics/highest", "/statistics/highest"})
    public ResponseEntity<SubscriptionResponse> getHighestCostSubscription() {
        return ResponseEntity.ok(service.getHighestCostSubscription());
    }

    @GetMapping({"/api/statistics/lowest", "/statistics/lowest"})
    public ResponseEntity<SubscriptionResponse> getLowestCostSubscription() {
        return ResponseEntity.ok(service.getLowestCostSubscription());
    }

    @GetMapping({"/api/statistics/average", "/statistics/average"})
    public ResponseEntity<Map<String, Object>> getAverageCost() {
        Map<String, Object> response = new HashMap<>();
        response.put("averageCost", service.getAverageCost());
        return ResponseEntity.ok(response);
    }

    @GetMapping({"/api/statistics/active-count", "/statistics/active-count"})
    public ResponseEntity<Map<String, Object>> getActiveCount() {
        Map<String, Object> response = new HashMap<>();
        response.put("activeCount", service.getActiveCount());
        return ResponseEntity.ok(response);
    }
}
