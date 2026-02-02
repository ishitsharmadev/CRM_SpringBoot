package com.crm.CRM.microservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import com.crm.CRM.repository.CustomerRepository;
import com.crm.CRM.repository.InteractionRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalesAnalyticsService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${sales.analytics.service.url:http://localhost:8081}")
    private String salesAnalyticsServiceUrl;
    
    public Map<String, Object> getSalesAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        try {
            // Local analytics calculation
            long totalCustomers = customerRepository.count();
            long totalInteractions = interactionRepository.count();
            
            // Calculate interaction types distribution using the new query method
            Map<String, Long> interactionTypeStats = getInteractionTypeStats();
            
            analytics.put("totalCustomers", totalCustomers);
            analytics.put("totalInteractions", totalInteractions);
            analytics.put("interactionTypeDistribution", interactionTypeStats);
            analytics.put("conversionRate", calculateConversionRate());
            analytics.put("avgInteractionsPerCustomer", totalCustomers > 0 ? (double) totalInteractions / totalCustomers : 0);
            
            // Try to get advanced analytics from external microservice
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> externalAnalytics = restTemplate.getForObject(
                    salesAnalyticsServiceUrl + "/api/analytics/advanced", Map.class);
                if (externalAnalytics != null) {
                    analytics.put("advancedAnalytics", externalAnalytics);
                }
            } catch (Exception e) {
                analytics.put("advancedAnalytics", "Service unavailable");
            }
            
        } catch (Exception e) {
            analytics.put("error", e.getMessage());
        }
        
        return analytics;
    }
    
    public Map<String, Long> getInteractionTypeStats() {
        Map<String, Long> stats = new HashMap<>();
        
        // Get interaction counts by type using the analytics query
        List<Object[]> results = interactionRepository.getInteractionTypeStats();
        
        for (Object[] result : results) {
            String type = (String) result[0];
            Long count = (Long) result[1];
            stats.put(type, count);
        }
        
        return stats;
    }
    
    private double calculateConversionRate() {
        // Simple conversion rate calculation (customize based on your business logic)
        long totalCustomers = customerRepository.count();
        long activeCustomers = totalCustomers; // This could be customers with recent interactions
        return totalCustomers > 0 ? (double) activeCustomers / totalCustomers * 100 : 0;
    }
}