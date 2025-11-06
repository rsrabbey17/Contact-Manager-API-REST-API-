package com.example.contactmanager.controller;

import com.example.contactmanager.dto.ContactRequest;
import com.example.contactmanager.entity.Contact;
import com.example.contactmanager.projection.ContactProjection;
import com.example.contactmanager.projection.ContactSummary;
import com.example.contactmanager.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin(origins = "*")
public class ContactController {

    @Autowired
    private ContactService contactService;


    // Endpoint 1
    @PostMapping
    public ResponseEntity<Contact> createContact(@Valid @RequestBody ContactRequest contactRequest) {
        Contact contact = new Contact(
                contactRequest.getFirstName(),
                contactRequest.getLastName(),
                contactRequest.getPhoneNumber(),
                contactRequest.getEmail(),
                contactRequest.getIsActive(),
                contactRequest.getCategory()
        );

        Contact savedContact = contactService.createContact(contact);
        return new ResponseEntity<>(savedContact, HttpStatus.CREATED);
    }

    // Endpoint 2
    @GetMapping("/{id}")
    public ResponseEntity<Contact> getContactById(@PathVariable Long id) {
        Optional<Contact> contact = contactService.getContactById(id);
        if (contact.isPresent()) {
            return new ResponseEntity<>(contact.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Endpoint 3
    @GetMapping("/search/name")
    public ResponseEntity<List<Contact>> searchByName(@RequestParam String term) {
        List<Contact> contacts = contactService.searchByName(term);
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }

    // Endpoint 4
    @GetMapping("/count-inactive")
    public ResponseEntity<Long> countInactiveContacts() {
        long count = contactService.countInactiveContacts();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    // Endpoint 5
    @GetMapping("/search/category")
    public ResponseEntity<List<ContactProjection>> getContactsByCategory(@RequestParam String category) {
        List<ContactProjection> contacts = contactService.getContactsByCategory(category);
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }

    // Endpoint 6
    @GetMapping("/active/page")
    public ResponseEntity<Page<ContactSummary>> getActiveContactsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<ContactSummary> contacts = contactService.getActiveContactsWithPagination(page, size, sortBy, direction);
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }

    // Endpoint 7
    @DeleteMapping("/delete-by-prefix")
    public ResponseEntity<String> deleteByPhonePrefix(@RequestParam String prefix) {
        int deletedCount = contactService.deleteByPhonePrefix(prefix);
        return new ResponseEntity<>(deletedCount + " contacts deleted successfully", HttpStatus.OK);
    }

    // Endpoint 8
    @PostMapping("/mass")
    public ResponseEntity<List<Contact>> createContacts(@Valid @RequestBody List<ContactRequest> contactRequests) {
        List<Contact> contacts = contactRequests.stream()
                .map(req -> new Contact(
                        req.getFirstName(),
                        req.getLastName(),
                        req.getPhoneNumber(),
                        req.getEmail(),
                        req.getIsActive(),
                        req.getCategory()
                ))
                .toList();

        List<Contact> savedContacts = contactService.createContacts(contacts);
        return new ResponseEntity<>(savedContacts, HttpStatus.CREATED);
    }

    // Additional endpoints for completeness
    @GetMapping
    public ResponseEntity<List<Contact>> getAllContacts() {
        List<Contact> contacts = contactService.getAllContacts();
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contact> updateContact(@PathVariable Long id, @Valid @RequestBody ContactRequest contactRequest) {
        Contact contact = new Contact(
                contactRequest.getFirstName(),
                contactRequest.getLastName(),
                contactRequest.getPhoneNumber(),
                contactRequest.getEmail(),
                contactRequest.getIsActive(),
                contactRequest.getCategory()
        );

        Contact updatedContact = contactService.updateContact(id, contact);
        return updatedContact != null
                ? new ResponseEntity<>(updatedContact, HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}