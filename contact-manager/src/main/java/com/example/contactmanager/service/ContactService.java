package com.example.contactmanager.service;

import com.example.contactmanager.entity.Contact;
import com.example.contactmanager.projection.ContactProjection;
import com.example.contactmanager.projection.ContactSummary;
import com.example.contactmanager.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ContactService {

    @Autowired
    private ContactRepository contactRepository;

    // Endpoint 1
    @Transactional
    public Contact createContact(Contact contact) {
        return contactRepository.save(contact);
    }

    // Endpoint 2
    public Optional<Contact> getContactById(Long id) {
        return contactRepository.findById(id);
    }

    // Endpoint 3
    public List<Contact> searchByName(String term) {
        return contactRepository.findByFirstNameContainingIgnoreCase(term);
    }

    // Endpoint 4
    public long countInactiveContacts() {
        return contactRepository.countByIsActiveFalse();
    }

    // Endpoint 5
    public List<ContactProjection> getContactsByCategory(String category) {
        return contactRepository.findFirstNameAndEmailByCategory(category);
    }

    // Endpoint 6
    public Page<ContactSummary> getActiveContactsWithPagination(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return contactRepository.findByIsActiveTrue(pageable);
    }

    // Endpoint 7
    @Transactional
    public int deleteByPhonePrefix(String prefix) {
        return contactRepository.deleteByPhoneNumberStartingWith(prefix);
    }

    // Endpoint 8
    @Transactional
    public List<Contact> createContacts(List<Contact> contacts) {
        return contactRepository.saveAll(contacts);
    }

    // Additional methods for completeness

    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @Transactional
    public Contact updateContact(Long id, Contact contactDetails) {
        Optional<Contact> optionalContact = contactRepository.findById(id);
        if (optionalContact.isPresent()) {
            Contact contact = optionalContact.get();
            contact.setFirstName(contactDetails.getFirstName());
            contact.setLastName(contactDetails.getLastName());
            contact.setPhoneNumber(contactDetails.getPhoneNumber());
            contact.setEmail(contactDetails.getEmail());
            contact.setIsActive(contactDetails.getIsActive());
            contact.setCategory(contactDetails.getCategory());
            return contactRepository.save(contact);
        }
        return null;
    }

    @Transactional
    public void deleteContact(Long id) {
        contactRepository.deleteById(id);
    }
}