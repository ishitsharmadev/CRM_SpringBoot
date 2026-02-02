package com.crm.CRM.repository;

import com.crm.CRM.entity.Interaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByCustomerId(Long customerId);
    List<Interaction> findByInteractionType(String interactionType);
    List<Interaction> findByCustomerIdOrderByInteractionDateDesc(Long customerId);
    Long countByInteractionType(String interactionType);
    
    // Pagination support
    Page<Interaction> findAll(Pageable pageable);
    Page<Interaction> findByCustomerId(Long customerId, Pageable pageable);
    Page<Interaction> findByInteractionType(String interactionType, Pageable pageable);
    
    // Advanced search and filtering
    @Query("SELECT i FROM Interaction i WHERE " +
           "(:customerId IS NULL OR i.customer.id = :customerId) AND " +
           "(:type IS NULL OR :type = '' OR LOWER(i.interactionType) LIKE LOWER(CONCAT('%', :type, '%'))) AND " +
           "(:startDate IS NULL OR i.interactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR i.interactionDate <= :endDate)")
    Page<Interaction> findInteractionsWithFilters(
        @Param("customerId") Long customerId,
        @Param("type") String type,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable);
    
    // Analytics queries
    @Query("SELECT i.interactionType, COUNT(i) FROM Interaction i GROUP BY i.interactionType")
    List<Object[]> getInteractionTypeStats();
    
    @Query("SELECT DATE(i.interactionDate), COUNT(i) FROM Interaction i " +
           "WHERE i.interactionDate >= :startDate GROUP BY DATE(i.interactionDate) ORDER BY DATE(i.interactionDate)")
    List<Object[]> getInteractionsByDateRange(@Param("startDate") LocalDateTime startDate);
}
