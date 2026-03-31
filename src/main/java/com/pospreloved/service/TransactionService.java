package com.pospreloved.service;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionService {
    List<TransactionHeader> findAll();
    List<TransactionHeader> findByDate(LocalDate date);
    Optional<TransactionHeader> findByInvoice(String invoice);
    List<TransactionDetail> findDetails(Long transactionId);
}
