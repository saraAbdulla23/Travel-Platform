package com.payment_service.controller;

import com.payment_service.model.PaymentEntity;
import com.payment_service.model.PaymentStatus;
import com.payment_service.repository.PaymentRepository;
import com.payment_service.service.PaypalPaymentService;
import com.paypal.api.payments.Payment;

import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/api/paypal")
public class PaypalCallbackController {

    private final PaymentRepository repository;
    private final RestTemplate restTemplate;
    private final PaypalPaymentService paypalService; // ✅ FIXED

    private static final String GATEWAY_URL =
            "http://BOOKING-SERVICE/api/bookings";

    private static final String FRONTEND_SUCCESS_URL =
            "http://localhost:4200/payment-success";

    public PaypalCallbackController(PaymentRepository repository,
                                    RestTemplate restTemplate,
                                    PaypalPaymentService paypalService) { // ✅ FIXED
        this.repository = repository;
        this.restTemplate = restTemplate;
        this.paypalService = paypalService;
    }

    // =========================
    // SUCCESS CALLBACK
    // =========================
    @GetMapping("/success")
    public String success(@RequestParam String paymentId,
                          @RequestParam("PayerID") String payerId) {

        try {
            PaymentEntity entity = repository.findByProviderPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // ✅ EXECUTE PAYMENT (REAL CONFIRMATION)
            Payment executed = paypalService.executePayment(paymentId, payerId);

            if (!"approved".equalsIgnoreCase(executed.getState())) {
                entity.setStatus(PaymentStatus.FAILED);
                entity.setUpdatedAt(LocalDateTime.now());
                repository.save(entity);

                return "redirect:" + FRONTEND_SUCCESS_URL + "?status=FAILED";
            }

            // ✅ CONFIRM BOOKING
            boolean bookingSuccess = confirmBooking(entity.getBookingId());

            if (!bookingSuccess) {
                entity.setStatus(PaymentStatus.FAILED);
                entity.setUpdatedAt(LocalDateTime.now());
                repository.save(entity);

                return "redirect:" + FRONTEND_SUCCESS_URL + "?status=BOOKING_FAILED";
            }

            entity.setStatus(PaymentStatus.SUCCESS);
            entity.setUpdatedAt(LocalDateTime.now());
            repository.save(entity);

            return "redirect:" + FRONTEND_SUCCESS_URL
                    + "?paymentId=" + paymentId
                    + "&status=SUCCESS";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:" + FRONTEND_SUCCESS_URL + "?status=ERROR";
        }
    }

    // =========================
    // CANCEL CALLBACK
    // =========================
    @GetMapping("/cancel")
    public String cancel(@RequestParam String paymentId) {

        PaymentEntity entity = repository.findByProviderPaymentId(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        entity.setStatus(PaymentStatus.CANCELLED);
        entity.setUpdatedAt(LocalDateTime.now());

        repository.save(entity);

        return "redirect:http://localhost:4200/payment-cancel";
    }

    // =========================
    // BOOKING CALL
    // =========================
    private boolean confirmBooking(Long bookingId) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 🔐 Internal trusted call
            headers.set("X-INTERNAL-CALL", "payment-service");

            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    GATEWAY_URL + "/" + bookingId + "/confirm-payment",
                    HttpMethod.PUT,
                    request,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception ex) {
            System.out.println("❌ Booking service call failed: " + ex.getMessage());
            return false;
        }
    }
}