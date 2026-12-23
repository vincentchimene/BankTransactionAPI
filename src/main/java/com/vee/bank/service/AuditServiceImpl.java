package com.vee.bank.service;

import com.vee.bank.entity.AuditLog;
import com.vee.bank.enums.AuditStatus;
import com.vee.bank.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuccess(String httpMethod, String endpoint, String requestPayload, int httpStatus, String message) {
        save(httpMethod, endpoint, requestPayload, httpStatus, message, AuditStatus.SUCCESS);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(String httpMethod, String endpoint, String requestPayload, int httpStatus, String message) {
        save(httpMethod, endpoint, requestPayload, httpStatus, message, AuditStatus.FAILURE);
    }

    private void save(String httpMethod, String endpoint, String requestPayload, int httpStatus, String message, AuditStatus status) {
        AuditLog log = AuditLog.builder()
                .httpMethod(httpMethod)
                .endpoint(endpoint)
                .requestPayload(truncate(requestPayload, 2000))
                .httpStatus(httpStatus)
                .message(truncate(message, 1000))
                .status(status)
                .build();
        auditLogRepository.save(log);
    }

    private String truncate(String value, int maxLength){
        if (value == null) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
