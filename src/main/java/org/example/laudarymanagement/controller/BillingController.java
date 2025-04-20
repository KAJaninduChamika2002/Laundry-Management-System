package org.example.laudarymanagement.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.laudarymanagement.model.Invoice;
import org.example.laudarymanagement.model.Order;
import org.example.laudarymanagement.model.Payment;
import org.example.laudarymanagement.model.Price;
import org.example.laudarymanagement.service.BillingService;
import org.example.laudarymanagement.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/billing")
@CrossOrigin(origins = "*")
public class BillingController {

    private final BillingService billingService;
    private final OrderService orderService;

    public BillingController(BillingService billingService, OrderService orderService) {
        this.billingService = billingService;
        this.orderService = orderService;
    }

    // Prices (supplier manager/admin)
    public record PriceReq(String serviceType, BigDecimal amount) {}
    @PostMapping("/prices")
    public ResponseEntity<Price> setPrice(@RequestBody PriceReq req) {
        Order.ServiceType type = Order.ServiceType.valueOf(req.serviceType().toUpperCase());
        return ResponseEntity.ok(billingService.setPrice(type, req.amount()));
    }
    @GetMapping("/prices")
    public List<Price> listPrices() { return billingService.listPrices(); }

    // Invoices
    @PostMapping("/invoices/generate/{orderId}")
    public ResponseEntity<?> generate(@PathVariable Long orderId) {
        Optional<Order> order = orderService.listAll().stream().filter(o -> o.getId().equals(orderId)).findFirst();
        if (order.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        return ResponseEntity.ok(billingService.generateInvoiceForOrder(order.get()));
    }
    @GetMapping("/invoices/user")
    public List<Invoice> userInvoices(@RequestParam String email) { return billingService.userInvoices(email); }
    @GetMapping("/invoices/outstanding")
    public List<Invoice> outstanding() { return billingService.outstandingInvoices(); }

    @GetMapping("/invoices")
    public List<Invoice> invoicesByStatus(@RequestParam(required = false) String status) {
        Invoice.Status st = null;
        if (status != null && !status.isBlank()) {
            try { st = Invoice.Status.valueOf(status.toUpperCase()); } catch (IllegalArgumentException ignored) {}
        }
        return billingService.listInvoicesByStatus(st);
    }

    // Payments
    public record PaymentReq(Long invoiceId, String method, BigDecimal amount) {}
    @PostMapping("/payments")
    public ResponseEntity<Payment> pay(@RequestBody PaymentReq req) {
        Payment.Method method = Payment.Method.valueOf(req.method().toUpperCase());
        Payment p = billingService.recordPayment(req.invoiceId(), method, req.amount());
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }
    @GetMapping("/payments")
    public List<Payment> payments(@RequestParam Long invoiceId) { return billingService.paymentsForInvoice(invoiceId); }

    // Reports
    @GetMapping("/reports/summary")
    public Map<String, Object> summary() { return billingService.summaryReport(); }
}


