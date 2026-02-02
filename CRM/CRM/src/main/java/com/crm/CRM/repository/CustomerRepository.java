package com.crm.CRM.repository;

import com.crm.CRM.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findByFirstNameContainingIgnoreCase(String firstName);
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    List<Customer> findByCompanyContainingIgnoreCase(String company);
    boolean existsByEmail(String email);
    
    // Pagination support
    Page<Customer> findAll(Pageable pageable);
    Page<Customer> findByFirstNameContainingIgnoreCase(String firstName, Pageable pageable);
    Page<Customer> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);
    Page<Customer> findByCompanyContainingIgnoreCase(String company, Pageable pageable);
    
    // Advanced search
    @Query("SELECT c FROM Customer c WHERE " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.company) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Customer> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);
}
