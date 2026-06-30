package com.user_service.service;

import com.user_service.model.AuditLog;
import com.user_service.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository repository;

    public void log(Long userId, String action, String details, String ip) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setDetails(details);
        log.setIpAddress(ip);
        log.setTimestamp(LocalDateTime.now());

        repository.save(log);
    }
}