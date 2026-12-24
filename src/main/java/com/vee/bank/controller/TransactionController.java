package com.vee.bank.controller;

import com.vee.bank.dto.request.DoTransferRequest;
import com.vee.bank.dto.response.TransferResponse;
import com.vee.bank.service.AuditService;
import com.vee.bank.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1transactions")
public class TransactionController {
    private final TransactionService transactionService;
    private final AuditService auditService;


    public TransactionController(TransactionService transactionService, AuditService auditService) {
        this.transactionService = transactionService;
        this.auditService = auditService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(
            @Valid @RequestBody DoTransferRequest request,
            HttpServletRequest httpRequest) {

        String payload = request.toString();
        try{
            TransferResponse transferResponse = transactionService.transfer(request);
            auditService.logSuccess("POST", httpRequest.getRequestURI(),
                    payload, HttpStatus.CREATED.value(), "Transfer completed");
            return ResponseEntity.status(HttpStatus.CREATED).body(transferResponse);
        } catch (RuntimeException ex) {
            auditService.logFailure("POST", httpRequest.getRequestURI(),
                    payload, HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.getMessage());
            throw ex;
        }
    }


}
