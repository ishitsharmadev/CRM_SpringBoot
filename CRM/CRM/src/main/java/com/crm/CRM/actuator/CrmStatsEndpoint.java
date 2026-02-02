package com.crm.CRM.actuator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.crm.CRM.repository.CustomerRepository;
import com.crm.CRM.repository.InteractionRepository;
import com.crm.CRM.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/actuator/crm-stats")
public class CrmStatsEndpoint {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getCrmStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            long customerCount = customerRepository.count();
            long interactionCount = interactionRepository.count();
            long userCount = userRepository.count();
            
            stats.put("totalCustomers", customerCount);
            stats.put("totalInteractions", interactionCount);
            stats.put("totalUsers", userCount);
            stats.put("averageInteractionsPerCustomer", customerCount > 0 ? (double) interactionCount / customerCount : 0);
            stats.put("status", "healthy");
        } catch (Exception e) {
            stats.put("status", "error");
            stats.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(stats);
    }
}