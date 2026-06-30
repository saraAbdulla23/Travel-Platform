package com.payment_service.controller;

import com.payment_service.model.PaymentEntity;
import com.payment_service.model.PaymentStatus;
import com.payment_service.repository.PaymentRepository;
import com.payment_service.service.StripePaymentService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/api/stripe")
public class StripeCallbackController {

    private final PaymentRepository repository;
    private final StripePaymentService stripeService;
    private final RestTemplate restTemplate;

    private static final String FRONTEND_SUCCESS_URL =
            "http://localhost:4200/payment-success";

    private static final String FRONTEND_CANCEL_URL =
            "http://localhost:4200/payment-cancel";

    private static final String BOOKING_SERVICE =
            "http://BOOKING-SERVICE/api/bookings";

    public StripeCallbackController(PaymentRepository repository,
                                    StripePaymentService stripeService,
                                    RestTemplate restTemplate) {
        this.repository = repository;
        this.stripeService = stripeService;
        this.restTemplate = restTemplate;
    }

    // =========================
    // SUCCESS CALLBACK
    // =========================
    @GetMapping("/success")
    public String success(@RequestParam("session_id") String sessionId) {

        try {
            PaymentEntity entity = repository
                    .findByProviderPaymentId(sessionId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // ✅ Idempotency protection
            if (entity.getStatus() == PaymentStatus.SUCCESS) {
                return "redirect:" + FRONTEND_SUCCESS_URL + "?status=SUCCESS";
            }

            // ✅ VERIFY PAYMENT (Stripe equivalent of execute)
            boolean paid = stripeService.verifySessionPaid(sessionId);

            if (!paid) {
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

            return "redirect:" + FRONTEND_SUCCESS_URL + "?status=SUCCESS";

        } catch (Exception e) {
            return "redirect:" + FRONTEND_SUCCESS_URL + "?status=ERROR";
        }
    }

    // =========================
    // CANCEL CALLBACK
    // =========================
    @GetMapping("/cancel")
    public String cancel(@RequestParam("session_id") String sessionId) {

        PaymentEntity entity = repository
                .findByProviderPaymentId(sessionId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        entity.setStatus(PaymentStatus.CANCELLED);
        entity.setUpdatedAt(LocalDateTime.now());

        repository.save(entity);

        return "redirect:" + FRONTEND_CANCEL_URL;
    }

    // =========================
    // BOOKING CALL
    // =========================
    private boolean confirmBooking(Long bookingId) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-INTERNAL-CALL", "payment-service");

            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    BOOKING_SERVICE + "/" + bookingId + "/confirm-payment",
                    HttpMethod.PUT,
                    request,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception ex) {
            return false;
        }
    }
}