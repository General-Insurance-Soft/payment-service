package app.g_agent.payment_service.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import app.g_agent.payment_service.dto.PaymentDto;
import app.g_agent.payment_service.model.Payment;
import app.g_agent.payment_service.service.PaymentService;
import app.g_agent.payment_service.commons.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @GetMapping("/get-payments")
    public ResponseEntity<?> getPayments(
            HttpServletRequest request,
            @RequestHeader MultiValueMap<String, String> headers,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Message message = new Message();

        try {
            return ResponseEntity.ok(paymentService.getPayments(request, headers, page, size));
        } catch (Exception ex) {
            logger.error("Error getting payments ", ex);
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
    }

    @GetMapping("/dashboard-metrics")
    public ResponseEntity<?> getDashboardMetrics(
            HttpServletRequest request,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            Message message = new Message();
            message.setMessage("The start date must not be after the end date");
            return ResponseEntity.badRequest().body(message);
        }
        try {
            return ResponseEntity.ok(paymentService.getDashboardMetrics(request, from, to));
        } catch (Exception ex) {
            Message message = new Message();
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(message);
        }
    }

    @GetMapping("/get")
    public ResponseEntity<?> getPaymentById(HttpServletRequest request, @RequestParam Long id) {
        Message message = new Message();

        try {
            return ResponseEntity.ok(paymentService.getPaymentById(request, id));
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(501).body(message);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(HttpServletRequest request, @Valid @RequestBody PaymentDto paymentDto) {
        Message message = new Message();

        try {
            paymentService.createPayment(request, paymentDto);
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
        message.setMessage("Payment created successfully");
        return ResponseEntity.ok(message);

    }

    @PutMapping("/update")
    public ResponseEntity<?> updatePayment(HttpServletRequest request, @Valid @RequestBody PaymentDto paymentDto,
            @RequestParam Long id) {

        Message message = new Message();

        try {
            paymentService.updatePayment(request, paymentDto, id);
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
        message.setMessage("Payment updated successfully");
        return ResponseEntity.ok(message);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deletePayment(HttpServletRequest request, @RequestParam Long id) {
        Message message = new Message();

        try {
            paymentService.deletePayment(request, id);
        } catch (Exception ex) {
            message.setMessage(ex.getMessage());
            return ResponseEntity.status(403).body(message);
        }
        message.setMessage("Payment deleted successfully");
        return ResponseEntity.ok(message);
    }

    @PostMapping("/search")
    public ResponseEntity<List<PaymentDto>> searchPayment(HttpServletRequest request,
            @RequestHeader MultiValueMap<String, String> headers,
            @RequestParam(required = false) String keyword) {
        List<PaymentDto> results = new ArrayList<>();
        try {
            results = paymentService.searchPayments(request, headers, keyword);
        } catch (Exception e) {
            logger.info("Error searching payments " + e.getMessage());
        }
        return ResponseEntity.ok(results);
    }

}
