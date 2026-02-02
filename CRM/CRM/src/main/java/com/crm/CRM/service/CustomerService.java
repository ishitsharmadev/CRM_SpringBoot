package com.crm.CRM.service;


import com.crm.CRM.dto.CustomerDTO;
import com.crm.CRM.entity.Customer;
import com.crm.CRM.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CustomerDTO> getCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new RuntimeException("Customer with email " + customerDTO.getEmail() + " already exists");
        }
        
        Customer customer = convertToEntity(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }
    
    public Optional<CustomerDTO> updateCustomer(Long id, CustomerDTO customerDTO) {
        return customerRepository.findById(id)
                .map(existingCustomer -> {
                    if (!existingCustomer.getEmail().equals(customerDTO.getEmail()) && 
                        customerRepository.existsByEmail(customerDTO.getEmail())) {
                        throw new RuntimeException("Customer with email " + customerDTO.getEmail() + " already exists");
                    }
                    
                    existingCustomer.setFirstName(customerDTO.getFirstName());
                    existingCustomer.setLastName(customerDTO.getLastName());
                    existingCustomer.setEmail(customerDTO.getEmail());
                    existingCustomer.setPhoneNumber(customerDTO.getPhoneNumber());
                    existingCustomer.setCompany(customerDTO.getCompany());
                    
                    Customer updatedCustomer = customerRepository.save(existingCustomer);
                    return convertToDTO(updatedCustomer);
                });
    }
    
    public boolean deleteCustomer(Long id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public List<CustomerDTO> searchCustomers(String searchTerm) {
        List<Customer> customers = customerRepository.findByFirstNameContainingIgnoreCase(searchTerm);
        customers.addAll(customerRepository.findByLastNameContainingIgnoreCase(searchTerm));
        customers.addAll(customerRepository.findByCompanyContainingIgnoreCase(searchTerm));
        
        return customers.stream()
                .distinct()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Page<CustomerDTO> getCustomersPaged(Pageable pageable) {
        Page<Customer> customers = customerRepository.findAll(pageable);
        return customers.map(this::convertToDTO);
    }
    
    public Page<CustomerDTO> searchCustomers(String searchTerm, Pageable pageable) {
        Page<Customer> customers = customerRepository.findBySearchTerm(searchTerm, pageable);
        return customers.map(this::convertToDTO);
    }
    
    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhoneNumber(customer.getPhoneNumber());
        dto.setCompany(customer.getCompany());
        return dto;
    }
    
    private Customer convertToEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhoneNumber(dto.getPhoneNumber());
        customer.setCompany(dto.getCompany());
        return customer;
    }
}

