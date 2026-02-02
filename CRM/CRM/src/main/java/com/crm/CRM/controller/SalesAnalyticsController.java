package com.crm.CRM.controller;

import com.crm.CRM.microservice.SalesAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping({"/api/sales-analytics", "/api/analytics"})
public class SalesAnalyticsController {
    
    @Autowired
    private SalesAnalyticsService salesAnalyticsService;
    
    // Keep the existing sales-analytics root and also expose an /overview alias under /api/analytics
    @GetMapping
    public ResponseEntity<Map<String, Object>> getSalesAnalytics() {
        Map<String, Object> analytics = salesAnalyticsService.getSalesAnalytics();
        return ResponseEntity.ok(analytics);
    }

    // /api/sales-analytics/dashboard and /api/analytics/dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Map<String, Object> analytics = salesAnalyticsService.getSalesAnalytics();
        return ResponseEntity.ok(analytics);
    }

    // New: provide the same data at /api/analytics/overview (frontend expects this path)
    @GetMapping({"/overview"})
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> analytics = salesAnalyticsService.getSalesAnalytics();
        return ResponseEntity.ok(analytics);
    }

    // New: return simple interaction type distribution at /api/analytics/interactions/types
    @GetMapping({"/interactions/types"})
    public ResponseEntity<Map<String, Long>> getInteractionTypes() {
        Map<String, Long> stats = salesAnalyticsService.getInteractionTypeStats();
        return ResponseEntity.ok(stats);
    }
}