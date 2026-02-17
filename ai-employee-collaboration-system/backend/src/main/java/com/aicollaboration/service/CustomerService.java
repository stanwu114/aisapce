package com.aicollaboration.service;

import com.aicollaboration.entity.Customer;
import com.aicollaboration.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Optional<Customer> findById(UUID id) {
        return customerRepository.findById(id);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public List<Customer> searchByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Customer> findByType(String type) {
        return customerRepository.findByType(type);
    }

    public List<Customer> findByLevel(String level) {
        return customerRepository.findByLevel(level);
    }

    public List<Customer> findByIndustry(String industry) {
        return customerRepository.findByIndustry(industry);
    }

    public List<Customer> findCustomersRequiringFollowUp() {
        return customerRepository.findCustomersRequiringFollowUp(LocalDateTime.now());
    }

    public List<Customer> findCustomersRequiringFollowUpByDate(LocalDateTime date) {
        return customerRepository.findCustomersRequiringFollowUp(date);
    }

    public List<Customer> findByRelationshipScoreRange(Integer minScore, Integer maxScore) {
        return customerRepository.findByRelationshipScoreRange(minScore, maxScore);
    }

    public List<Customer> findKeyCustomers() {
        return customerRepository.findByLevel("KEY");
    }

    public List<Customer> findHighValueCustomers() {
        return customerRepository.findByRelationshipScoreRange(80, 100);
    }

    @Transactional
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer create(Customer customer) {
        if (customer.getId() == null) {
            customer.setId(UUID.randomUUID());
        }
        return customerRepository.save(customer);
    }

    @Transactional
    public Optional<Customer> update(UUID id, Customer updatedCustomer) {
        return customerRepository.findById(id).map(existing -> {
            if (updatedCustomer.getName() != null) existing.setName(updatedCustomer.getName());
            if (updatedCustomer.getShortName() != null) existing.setShortName(updatedCustomer.getShortName());
            if (updatedCustomer.getType() != null) existing.setType(updatedCustomer.getType());
            if (updatedCustomer.getIndustry() != null) existing.setIndustry(updatedCustomer.getIndustry());
            if (updatedCustomer.getRegion() != null) existing.setRegion(updatedCustomer.getRegion());
            if (updatedCustomer.getAddress() != null) existing.setAddress(updatedCustomer.getAddress());
            if (updatedCustomer.getLevel() != null) existing.setLevel(updatedCustomer.getLevel());
            if (updatedCustomer.getOrgStructure() != null) existing.setOrgStructure(updatedCustomer.getOrgStructure());
            if (updatedCustomer.getRelationshipScore() != null) existing.setRelationshipScore(updatedCustomer.getRelationshipScore());
            if (updatedCustomer.getTags() != null) existing.setTags(updatedCustomer.getTags());
            if (updatedCustomer.getNotes() != null) existing.setNotes(updatedCustomer.getNotes());
            if (updatedCustomer.getWebsite() != null) existing.setWebsite(updatedCustomer.getWebsite());
            if (updatedCustomer.getLastContactAt() != null) existing.setLastContactAt(updatedCustomer.getLastContactAt());
            if (updatedCustomer.getNextFollowUpAt() != null) existing.setNextFollowUpAt(updatedCustomer.getNextFollowUpAt());
            return customerRepository.save(existing);
        });
    }

    @Transactional
    public Optional<Customer> updateRelationshipScore(UUID id, Integer score) {
        return customerRepository.findById(id).map(customer -> {
            customer.setRelationshipScore(score);
            return customerRepository.save(customer);
        });
    }

    @Transactional
    public Optional<Customer> updateLastContactAndScheduleFollowUp(UUID id, LocalDateTime lastContact, LocalDateTime nextFollowUp) {
        return customerRepository.findById(id).map(customer -> {
            customer.setLastContactAt(lastContact);
            customer.setNextFollowUpAt(nextFollowUp);
            return customerRepository.save(customer);
        });
    }

    @Transactional
    public Optional<Customer> scheduleFollowUp(UUID id, LocalDateTime followUpDate) {
        return customerRepository.findById(id).map(customer -> {
            customer.setNextFollowUpAt(followUpDate);
            return customerRepository.save(customer);
        });
    }

    @Transactional
    public Optional<Customer> recordContact(UUID id) {
        return customerRepository.findById(id).map(customer -> {
            customer.setLastContactAt(LocalDateTime.now());
            return customerRepository.save(customer);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        customerRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return customerRepository.existsById(id);
    }

    public long count() {
        return customerRepository.count();
    }
}
