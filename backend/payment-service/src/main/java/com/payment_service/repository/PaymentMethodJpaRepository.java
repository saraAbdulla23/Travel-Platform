package com.payment_service.repository;

import com.payment_service.model.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentMethodJpaRepository extends JpaRepository<PaymentMethodEntity, Long> {
}