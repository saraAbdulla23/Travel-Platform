package com.payment_service.repository;

import com.payment_service.model.PaymentMethodNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;

import java.util.Optional;

public interface PaymentMethodNeo4jRepository extends Neo4jRepository<PaymentMethodNode, Long> {
    Optional<PaymentMethodNode> findByPaymentMethodId(Long paymentMethodId);
}