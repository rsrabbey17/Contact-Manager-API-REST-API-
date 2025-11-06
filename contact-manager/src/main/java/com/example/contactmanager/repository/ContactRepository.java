package com.example.contactmanager.repository;

import com.example.contactmanager.entity.Contact;
import com.example.contactmanager.projection.ContactProjection;
import com.example.contactmanager.projection.ContactSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Endpoint 3
    List<Contact> findByFirstNameContainingIgnoreCase(String term);

    // Endpoint 4
    long countByIsActiveFalse();

    // Endpoint 5
    @Query("SELECT c.firstName as firstName, c.email as email FROM Contact c WHERE c.category = :category")
    List<ContactProjection> findFirstNameAndEmailByCategory(@Param("category") String category);

    // Endpoint 6
    Page<ContactSummary> findByIsActiveTrue(Pageable pageable);

    // Endpoint 7
    @Modifying
    @Query("DELETE FROM Contact c WHERE c.phoneNumber LIKE :prefix%")
    int deleteByPhoneNumberStartingWith(@Param("prefix") String prefix);

    // Additional useful queries
    Optional<Contact> findByEmail(String email);
    List<Contact> findByCategoryAndIsActiveTrue(String category);
    List<Contact> findByIsActive(Boolean isActive);
}
