package com.aicollaboration.controller;

import com.aicollaboration.entity.Contact;
import com.aicollaboration.entity.Customer;
import com.aicollaboration.entity.Interaction;
import com.aicollaboration.service.ContactService;
import com.aicollaboration.service.CustomerService;
import com.aicollaboration.service.InteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Customer Management
 * Base Path: /customers
 */
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final ContactService contactService;
    private final InteractionService interactionService;

    /**
     * GET /customers - Get all customers with optional filters
     * Query Parameters: type, level, region, keyword, needFollowUp
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCustomers(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean needFollowUp,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        try {
            List<Customer> customers;
            
            if (type != null) {
                customers = customerService.findByType(type);
            } else if (level != null) {
                customers = customerService.findByLevel(level);
            } else if (keyword != null && !keyword.trim().isEmpty()) {
                customers = customerService.searchByName(keyword);
            } else if (Boolean.TRUE.equals(needFollowUp)) {
                customers = customerService.findCustomersRequiringFollowUp();
            } else {
                customers = customerService.findAll();
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), customers.size());
            List<Customer> paginatedCustomers = customers.subList(
                Math.min(start, customers.size()),
                Math.min(end, customers.size())
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("items", paginatedCustomers);
            data.put("total", customers.size());
            data.put("page", pageable.getPageNumber());
            data.put("pageSize", pageable.getPageSize());
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve customers: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /customers - Create a new customer
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCustomer(@RequestBody Customer customer) {
        try {
            Customer createdCustomer = customerService.create(customer);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Customer created successfully");
            response.put("data", createdCustomer);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to create customer: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /customers/{id} - Get customer details
     * Includes: projects, contacts, interactions
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCustomerById(@PathVariable UUID id) {
        try {
            return customerService.findById(id)
                .map(customer -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Success");
                    
                    Map<String, Object> customerData = new HashMap<>();
                    customerData.put("customer", customer);
                    customerData.put("projects", List.of());
                    customerData.put("contacts", List.of());
                    customerData.put("interactions", List.of());
                    
                    response.put("data", customerData);
                    
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Customer not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve customer: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /customers/{id} - Update a customer
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCustomer(
            @PathVariable UUID id,
            @RequestBody Customer customer) {
        try {
            return customerService.update(id, customer)
                .map(updatedCustomer -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Customer updated successfully");
                    response.put("data", updatedCustomer);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Customer not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to update customer: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /customers/{id}/contacts - List customer contacts
     */
    @GetMapping("/{id}/contacts")
    public ResponseEntity<Map<String, Object>> getCustomerContacts(@PathVariable UUID id) {
        try {
            if (!customerService.existsById(id)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 404);
                errorResponse.put("message", "Customer not found");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            List<Contact> contacts = contactService.findAll().stream()
                .filter(c -> id.equals(c.getCustomerId()))
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            response.put("data", contacts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve contacts: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /customers/{id}/contacts - Add a contact to customer
     */
    @PostMapping("/{id}/contacts")
    public ResponseEntity<Map<String, Object>> addCustomerContact(
            @PathVariable UUID id,
            @RequestBody Contact contact) {
        try {
            if (!customerService.existsById(id)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 404);
                errorResponse.put("message", "Customer not found");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            contact.setCustomerId(id);
            Contact createdContact = contactService.create(contact);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Contact added successfully");
            response.put("data", createdContact);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to add contact: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /customers/{id}/interactions - List customer interactions
     */
    @GetMapping("/{id}/interactions")
    public ResponseEntity<Map<String, Object>> getCustomerInteractions(@PathVariable UUID id) {
        try {
            if (!customerService.existsById(id)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 404);
                errorResponse.put("message", "Customer not found");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            List<Interaction> interactions = interactionService.findAll().stream()
                .filter(i -> id.equals(i.getCustomerId()))
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            response.put("data", interactions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve interactions: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /customers/{id}/interactions - Add interaction
     * Query Parameter: autoSummary - Enable AI summary generation
     */
    @PostMapping("/{id}/interactions")
    public ResponseEntity<Map<String, Object>> addCustomerInteraction(
            @PathVariable UUID id,
            @RequestBody Interaction interaction,
            @RequestParam(required = false, defaultValue = "false") Boolean autoSummary) {
        try {
            if (!customerService.existsById(id)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 404);
                errorResponse.put("message", "Customer not found");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            interaction.setCustomerId(id);
            
            Interaction createdInteraction;
            if (Boolean.TRUE.equals(autoSummary)) {
                createdInteraction = interactionService.recordInteraction(interaction);
            } else {
                createdInteraction = interactionService.create(interaction);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Interaction recorded successfully");
            response.put("data", createdInteraction);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to record interaction: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
