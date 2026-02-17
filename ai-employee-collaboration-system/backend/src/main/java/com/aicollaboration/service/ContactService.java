package com.aicollaboration.service;

import com.aicollaboration.entity.Contact;
import com.aicollaboration.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    public Optional<Contact> findById(UUID id) {
        return contactRepository.findById(id);
    }

    public List<Contact> findAll() {
        return contactRepository.findAll();
    }

    @Transactional
    public Contact save(Contact contact) {
        return contactRepository.save(contact);
    }

    @Transactional
    public Contact create(Contact contact) {
        if (contact.getId() == null) {
            contact.setId(UUID.randomUUID());
        }
        return contactRepository.save(contact);
    }

    @Transactional
    public Optional<Contact> update(UUID id, Contact updatedContact) {
        return contactRepository.findById(id).map(existing -> {
            if (updatedContact.getCustomerId() != null) existing.setCustomerId(updatedContact.getCustomerId());
            if (updatedContact.getName() != null) existing.setName(updatedContact.getName());
            if (updatedContact.getTitle() != null) existing.setTitle(updatedContact.getTitle());
            if (updatedContact.getDepartment() != null) existing.setDepartment(updatedContact.getDepartment());
            if (updatedContact.getEmail() != null) existing.setEmail(updatedContact.getEmail());
            if (updatedContact.getMobile() != null) existing.setMobile(updatedContact.getMobile());
            if (updatedContact.getWechat() != null) existing.setWechat(updatedContact.getWechat());
            if (updatedContact.getRole() != null) existing.setRole(updatedContact.getRole());
            if (updatedContact.getImportance() != null) existing.setImportance(updatedContact.getImportance());
            if (updatedContact.getBirthday() != null) existing.setBirthday(updatedContact.getBirthday());
            if (updatedContact.getPreferences() != null) existing.setPreferences(updatedContact.getPreferences());
            if (updatedContact.getNotes() != null) existing.setNotes(updatedContact.getNotes());
            return contactRepository.save(existing);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        contactRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (contactRepository.existsById(id)) {
            contactRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return contactRepository.existsById(id);
    }

    public long count() {
        return contactRepository.count();
    }
}
