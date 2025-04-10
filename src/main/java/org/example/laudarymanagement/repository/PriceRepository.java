package org.example.laudarymanagement.repository;

import java.util.Optional;
import org.example.laudarymanagement.model.Order;
import org.example.laudarymanagement.model.Price;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceRepository extends JpaRepository<Price, Long> {
    Optional<Price> findByServiceType(Order.ServiceType serviceType);
}





