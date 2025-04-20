package org.example.laudarymanagement.controller;

import jakarta.validation.Valid;
import org.example.laudarymanagement.model.Inquiry;
import org.example.laudarymanagement.repository.InquiryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin(origins = "*")
public class InquiryController {

    private final InquiryRepository inquiryRepository;

    public InquiryController(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    @GetMapping
    public List<Inquiry> listByUser(@RequestParam("email") String email) {
        return inquiryRepository.findByUserEmailOrderByCreatedAtDesc(email);
    }

    @PostMapping
    public ResponseEntity<Inquiry> create(@Valid @RequestBody Inquiry inquiry) {
        Inquiry saved = inquiryRepository.save(inquiry);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Inquiry> update(@PathVariable Long id, @Valid @RequestBody Inquiry incoming) {
        Optional<Inquiry> existingOpt = inquiryRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Inquiry existing = existingOpt.get();
        existing.setSubject(incoming.getSubject());
        existing.setMessage(incoming.getMessage());
        existing.setStatus(incoming.getStatus());
        Inquiry saved = inquiryRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!inquiryRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        inquiryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Admin endpoints
    @GetMapping("/all")
    public List<Inquiry> listAll() {
        return inquiryRepository.findAll();
    }

    @PostMapping("/{id}/reply")
    public ResponseEntity<Inquiry> reply(@PathVariable Long id, @RequestBody ReplyRequest request) {
        Optional<Inquiry> existingOpt = inquiryRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Inquiry inquiry = existingOpt.get();
        inquiry.setAdminReply(request.reply);
        inquiry.setStatus("replied");
        Inquiry saved = inquiryRepository.save(inquiry);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<Inquiry> submitReview(@PathVariable Long id, @RequestBody ReviewRequest request) {
        Optional<Inquiry> existingOpt = inquiryRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Inquiry inquiry = existingOpt.get();
        inquiry.setReviewText(request.reviewText);
        inquiry.setRating(request.rating);
        inquiry.setReviewedAt(Instant.now());
        inquiry.setStatus("reviewed");
        Inquiry saved = inquiryRepository.save(inquiry);
        return ResponseEntity.ok(saved);
    }

    public static class ReplyRequest { public String reply; }
    public static class ReviewRequest { 
        public String reviewText; 
        public Integer rating; 
    }
}





