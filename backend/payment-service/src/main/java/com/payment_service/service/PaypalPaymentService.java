package com.payment_service.service;

import com.paypal.api.payments.*;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaypalPaymentService {

    private final APIContext apiContext;

    public PaypalPaymentService(APIContext apiContext) {
        this.apiContext = apiContext;
    }

    // =========================
    // CREATE PAYMENT
    // =========================
    public Payment createPayment(
            Double total,
            String currency,
            String method,
            String intent,
            String description,
            String cancelUrl,
            String successUrl
    ) throws PayPalRESTException {

        Amount amount = new Amount();
        amount.setCurrency(currency);
        amount.setTotal(String.format("%.2f", total));

        Transaction transaction = new Transaction();
        transaction.setDescription(description);
        transaction.setAmount(amount);

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(transaction);

        Payer payer = new Payer();
        payer.setPaymentMethod(method.toLowerCase()); // safer than toUpperCase

        Payment payment = new Payment();
        payment.setIntent(intent);
        payment.setPayer(payer);
        payment.setTransactions(transactions);

        RedirectUrls redirectUrls = new RedirectUrls();
        redirectUrls.setCancelUrl(cancelUrl);
        redirectUrls.setReturnUrl(successUrl);

        payment.setRedirectUrls(redirectUrls);

        Payment createdPayment = payment.create(apiContext);

        System.out.println("🔥 PAYPAL PAYMENT CREATED: " + createdPayment.getId());

        return createdPayment;
    }

    // =========================
    // EXECUTE PAYMENT
    // =========================
    public Payment executePayment(String paymentId, String payerId)
            throws PayPalRESTException {

        Payment payment = new Payment();
        payment.setId(paymentId);

        PaymentExecution execution = new PaymentExecution();
        execution.setPayerId(payerId);

        Payment executed = payment.execute(apiContext, execution);

        System.out.println("🔥 PAYPAL EXECUTED STATE: " + executed.getState());

        return executed;
    }
}