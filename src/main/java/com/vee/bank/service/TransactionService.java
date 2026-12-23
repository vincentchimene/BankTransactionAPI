package com.vee.bank.service;

import com.vee.bank.dto.request.BuyAirtimeRequest;
import com.vee.bank.dto.request.DoTransferRequest;
import com.vee.bank.dto.response.AirtimeResponse;
import com.vee.bank.dto.response.TransactionResponse;
import com.vee.bank.dto.response.TransferResponse;

import java.util.List;

public interface TransactionService {

    TransferResponse transfer(DoTransferRequest request);

    AirtimeResponse buyAirtime(BuyAirtimeRequest request);

    List<TransactionResponse> getHistory(String accountNumber);


}
