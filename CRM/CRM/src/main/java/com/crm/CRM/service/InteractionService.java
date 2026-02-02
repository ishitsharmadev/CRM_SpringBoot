package com.crm.CRM.service;

import com.crm.CRM.dto.InteractionDTO;
import com.crm.CRM.entity.Customer;
import com.crm.CRM.entity.Interaction;
import com.crm.CRM.repository.CustomerRepository;
import com.crm.CRM.repository.InteractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InteractionService {
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<InteractionDTO> getAllInteractions() {
        return interactionRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<InteractionDTO> getInteractionById(Long id) {
        return interactionRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public List<InteractionDTO> getInteractionsByCustomerId(Long customerId) {
        return interactionRepository.findByCustomerIdOrderByInteractionDateDesc(customerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public InteractionDTO createInteraction(InteractionDTO interactionDTO) {
        Customer customer = customerRepository.findById(interactionDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + interactionDTO.getCustomerId()));
        
        Interaction interaction = convertToEntity(interactionDTO);
        interaction.setCustomer(customer);
        
        Interaction savedInteraction = interactionRepository.save(interaction);
        return convertToDTO(savedInteraction);
    }
    
    public Optional<InteractionDTO> updateInteraction(Long id, InteractionDTO interactionDTO) {
        return interactionRepository.findById(id)
                .map(existingInteraction -> {
                    existingInteraction.setInteractionType(interactionDTO.getInteractionType());
                    existingInteraction.setDescription(interactionDTO.getDescription());
                    
                    if (interactionDTO.getInteractionDate() != null) {
                        existingInteraction.setInteractionDate(interactionDTO.getInteractionDate());
                    }
                    
                    if (!existingInteraction.getCustomer().getId().equals(interactionDTO.getCustomerId())) {
                        Customer customer = customerRepository.findById(interactionDTO.getCustomerId())
                                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + interactionDTO.getCustomerId()));
                        existingInteraction.setCustomer(customer);
                    }
                    
                    Interaction updatedInteraction = interactionRepository.save(existingInteraction);
                    return convertToDTO(updatedInteraction);
                });
    }
    
    public boolean deleteInteraction(Long id) {
        if (interactionRepository.existsById(id)) {
            interactionRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public List<InteractionDTO> getInteractionsByType(String interactionType) {
        return interactionRepository.findByInteractionType(interactionType)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Page<InteractionDTO> getInteractionsPaged(Pageable pageable) {
        Page<Interaction> interactions = interactionRepository.findAll(pageable);
        return interactions.map(this::convertToDTO);
    }
    
    public Page<InteractionDTO> searchInteractions(Long customerId, String type, 
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<Interaction> interactions = interactionRepository.findInteractionsWithFilters(
            customerId, type, startDate, endDate, pageable);
        return interactions.map(this::convertToDTO);
    }
    
    private InteractionDTO convertToDTO(Interaction interaction) {
        InteractionDTO dto = new InteractionDTO();
        dto.setId(interaction.getId());
        dto.setInteractionType(interaction.getInteractionType());
        dto.setDescription(interaction.getDescription());
        dto.setInteractionDate(interaction.getInteractionDate());
        dto.setCustomerId(interaction.getCustomer().getId());
        return dto;
    }
    
    private Interaction convertToEntity(InteractionDTO dto) {
        Interaction interaction = new Interaction();
        interaction.setInteractionType(dto.getInteractionType());
        interaction.setDescription(dto.getDescription());
        if (dto.getInteractionDate() != null) {
            interaction.setInteractionDate(dto.getInteractionDate());
        }
        return interaction;
    }
}
