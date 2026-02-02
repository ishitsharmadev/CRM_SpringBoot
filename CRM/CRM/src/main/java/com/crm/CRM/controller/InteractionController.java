package com.crm.CRM.controller;

import com.crm.CRM.dto.InteractionDTO;
import com.crm.CRM.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {
    
    @Autowired
    private InteractionService interactionService;
    
    @GetMapping
    public ResponseEntity<List<InteractionDTO>> getAllInteractions() {
        List<InteractionDTO> interactions = interactionService.getAllInteractions();
        return ResponseEntity.ok(interactions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InteractionDTO> getInteractionById(@PathVariable Long id) {
        return interactionService.getInteractionById(id)
                .map(interaction -> ResponseEntity.ok(interaction))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<InteractionDTO>> getInteractionsByCustomerId(@PathVariable Long customerId) {
        List<InteractionDTO> interactions = interactionService.getInteractionsByCustomerId(customerId);
        return ResponseEntity.ok(interactions);
    }
    
    @GetMapping("/paged")
    public ResponseEntity<Page<InteractionDTO>> getInteractionsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "interactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<InteractionDTO> interactions = interactionService.getInteractionsPaged(pageable);
        return ResponseEntity.ok(interactions);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<InteractionDTO>> searchInteractions(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "interactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<InteractionDTO> interactions = interactionService.searchInteractions(
            customerId, type, startDate, endDate, pageable);
        return ResponseEntity.ok(interactions);
    }
    
    @PostMapping
    public ResponseEntity<?> createInteraction(@Valid @RequestBody InteractionDTO interactionDTO) {
        try {
            InteractionDTO createdInteraction = interactionService.createInteraction(interactionDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdInteraction);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInteraction(@PathVariable Long id, @Valid @RequestBody InteractionDTO interactionDTO) {
        try {
            return interactionService.updateInteraction(id, interactionDTO)
                    .map(interaction -> ResponseEntity.ok(interaction))
                    .orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInteraction(@PathVariable Long id) {
        if (interactionService.deleteInteraction(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/type/{interactionType}")
    public ResponseEntity<List<InteractionDTO>> getInteractionsByType(@PathVariable String interactionType) {
        List<InteractionDTO> interactions = interactionService.getInteractionsByType(interactionType);
        return ResponseEntity.ok(interactions);
    }
}

