package com.payment_service.service;

import com.payment_service.dto.*;
import com.payment_service.model.*;
import com.payment_service.repository.PaymentRepository;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.stereotype.Service;
import com.stripe.model.checkout.Session;
import java.time.LocalDateTime;

@Service
public class PaymentOrchestratorService {

    private final PaypalPaymentService paypalService;
    private final StripePaymentService stripeService;
    private final PaymentRepository repository;

    public PaymentOrchestratorService(PaypalPaymentService paypalService,
                                      StripePaymentService stripeService,
                                      PaymentRepository repository) {
        this.paypalService = paypalService;
        this.stripeService = stripeService;
        this.repository = repository;
    }

    public PaymentResponseDTO createPayment(PaymentRequestDTO dto)
            throws PayPalRESTException, StripeException {

        PaymentEntity entity = new PaymentEntity();
        entity.setBookingId(dto.getBookingId());
        entity.setAmount(dto.getAmount());
        entity.setCurrency(dto.getCurrency());
        entity.setProvider(dto.getProvider());
        entity.setStatus(PaymentStatus.PENDING);
        entity.setCreatedAt(LocalDateTime.now());

        repository.save(entity);

        if ("PAYPAL".equalsIgnoreCase(dto.getProvider())) {

            Payment paypalPayment = paypalService.createPayment(
                    dto.getAmount(),
                    dto.getCurrency(),
                    "paypal",
                    "sale",
                    "Booking payment",
                    "http://localhost:8086/api/paypal/cancel",
                    "http://localhost:8086/api/paypal/success"
            );

            String approvalUrl = paypalPayment.getLinks().stream()
                    .filter(l -> "approval_url".equalsIgnoreCase(l.getRel()))
                    .map(l -> l.getHref())
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Approval URL not found"));

            entity.setProviderPaymentId(paypalPayment.getId());
            repository.save(entity);

            PaymentResponseDTO response = new PaymentResponseDTO();
            response.setApprovalUrl(approvalUrl);
            response.setPaymentId(paypalPayment.getId());
            return response;
        }

        if ("STRIPE".equalsIgnoreCase(dto.getProvider())) {

            Session session = stripeService.createCheckoutSession(
                    dto.getAmount(),
                    dto.getCurrency(),
                    dto.getBookingId()
            );
        
            entity.setProviderPaymentId(session.getId()); // store session id
            repository.save(entity);
        
            PaymentResponseDTO response = new PaymentResponseDTO();
            response.setApprovalUrl(session.getUrl()); // 🔥 redirect URL
            response.setPaymentId(session.getId());
        
            return response;
        }

        throw new RuntimeException("Unsupported provider");
    }
}