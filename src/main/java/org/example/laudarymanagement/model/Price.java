package org.example.laudarymanagement.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "prices")
public class Price {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false, unique = true)
    private Order.ServiceType serviceType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order.ServiceType getServiceType() { return serviceType; }
    public void setServiceType(Order.ServiceType serviceType) { this.serviceType = serviceType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}





