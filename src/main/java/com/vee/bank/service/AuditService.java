package com.vee.bank.service;

public interface AuditService {

    void logSuccess(String httpMethod, String endpoint,
                    String requestPayload, int httpStatus, String message);

    void logFailure(String httpMethod, String endpoint,
                    String requestPayload, int httpStatus, String message);
}
