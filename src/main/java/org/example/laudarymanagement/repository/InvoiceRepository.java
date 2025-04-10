package org.example.laudarymanagement.repository;

import java.util.List;
import java.util.Optional;
import org.example.laudarymanagement.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByOrderId(Long orderId);
    List<Invoice> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<Invoice> findByStatusOrderByCreatedAtAsc(Invoice.Status status);
}





