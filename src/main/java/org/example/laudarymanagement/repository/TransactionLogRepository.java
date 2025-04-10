package org.example.laudarymanagement.repository;

import java.util.List;
import org.example.laudarymanagement.model.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long> {
    List<TransactionLog> findByReferenceOrderByCreatedAtDesc(String reference);
}





