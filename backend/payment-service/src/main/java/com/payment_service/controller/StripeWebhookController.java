package com.payment_service.controller;

import com.payment_service.model.PaymentEntity;
import com.payment_service.model.PaymentStatus;
import com.payment_service.repository.PaymentRepository;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/stripe/webhooks")
public class StripeWebhookController {

    private final PaymentRepository repository;

    private static final Logger logger =
            Logger.getLogger(StripeWebhookController.class.getName());

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    public StripeWebhookController(PaymentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public String handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            if ("checkout.session.completed".equals(event.getType())) {

                Session session = (Session) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);

                if (session == null) return "success";

                PaymentEntity entity = repository
                        .findByProviderPaymentId(session.getId())
                        .orElse(null);

                if (entity == null) return "success";

                // ✅ Idempotency protection
                if (entity.getStatus() == PaymentStatus.SUCCESS) {
                    return "success";
                }

                if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
                    entity.setStatus(PaymentStatus.FAILED);
                } else {
                    entity.setStatus(PaymentStatus.SUCCESS);
                }

                entity.setUpdatedAt(LocalDateTime.now());
                repository.save(entity);
            }

            return "success";

        } catch (Exception e) {
            logger.severe("Webhook error: " + e.getMessage());
            return "error";
        }
    }
}