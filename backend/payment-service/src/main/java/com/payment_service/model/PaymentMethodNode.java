package com.payment_service.model;

import lombok.*;
import org.springframework.data.neo4j.core.schema.*;

@Node("PaymentMethod")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodNode {

    @Id
    @GeneratedValue
    private Long id;

    private String methodType;
    private String provider;
    private Boolean isDefault;

    @Property("paymentMethodId")
    private Long paymentMethodId;
}