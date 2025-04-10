package org.example.laudarymanagement.repository;

import org.example.laudarymanagement.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findByUserEmailOrderByCreatedAtDesc(String userEmail);
}
