package com.payment_service.service;

import com.payment_service.dto.PaymentMethodDTO;
import com.payment_service.model.PaymentMethodEntity;
import com.payment_service.model.PaymentMethodNode;
import com.payment_service.repository.PaymentMethodJpaRepository;
import com.payment_service.repository.PaymentMethodNeo4jRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentMethodService {

    private final PaymentMethodJpaRepository jpaRepo;
    private final PaymentMethodNeo4jRepository neoRepo;

    public PaymentMethodService(PaymentMethodJpaRepository jpaRepo,
                                PaymentMethodNeo4jRepository neoRepo) {
        this.jpaRepo = jpaRepo;
        this.neoRepo = neoRepo;
    }

    @Transactional
    public PaymentMethodDTO create(PaymentMethodDTO dto) {
        PaymentMethodEntity entity = new PaymentMethodEntity();
        entity.setMethodType(dto.getMethodType());
        entity.setProvider(dto.getProvider());
        entity.setIsDefault(dto.getIsDefault());
        entity = jpaRepo.save(entity);

        PaymentMethodNode node = new PaymentMethodNode();
        node.setMethodType(dto.getMethodType());
        node.setProvider(dto.getProvider());
        node.setIsDefault(dto.getIsDefault());
        node.setPaymentMethodId(entity.getId());
        neoRepo.save(node);

        dto.setId(entity.getId());
        return dto;
    }

    public List<PaymentMethodDTO> getAll() {
        return jpaRepo.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public PaymentMethodDTO getById(Long id) {
        return jpaRepo.findById(id).map(this::mapToDTO).orElse(null);
    }

    @Transactional
    public PaymentMethodDTO update(Long id, PaymentMethodDTO dto) {
        PaymentMethodEntity entity = jpaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        entity.setMethodType(dto.getMethodType());
        entity.setProvider(dto.getProvider());
        entity.setIsDefault(dto.getIsDefault());
        jpaRepo.save(entity);

        PaymentMethodNode node = neoRepo.findByPaymentMethodId(id)
                .orElseThrow();

        node.setMethodType(dto.getMethodType());
        node.setProvider(dto.getProvider());
        node.setIsDefault(dto.getIsDefault());
        neoRepo.save(node);

        dto.setId(id);
        return dto;
    }

    @Transactional
    public void delete(Long id) {
        jpaRepo.deleteById(id);
        neoRepo.findByPaymentMethodId(id).ifPresent(neoRepo::delete);
    }

    private PaymentMethodDTO mapToDTO(PaymentMethodEntity entity) {
        PaymentMethodNode node = neoRepo.findByPaymentMethodId(entity.getId()).orElse(null);

        PaymentMethodDTO dto = new PaymentMethodDTO();
        dto.setId(entity.getId());
        dto.setMethodType(entity.getMethodType());
        dto.setProvider(entity.getProvider());
        dto.setIsDefault(entity.getIsDefault());

        if (node != null) {
            dto.setMethodType(node.getMethodType());
            dto.setProvider(node.getProvider());
            dto.setIsDefault(node.getIsDefault());
        }

        return dto;
    }
}