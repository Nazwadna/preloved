package com.pospreloved.repository;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    TransactionHeader save(TransactionHeader header);
    Optional<TransactionHeader> findById(Long id);
    Optional<TransactionHeader> findByInvoice(String invoice);
    List<TransactionHeader> findAll();
    List<TransactionHeader> findByDate(LocalDate date);
    List<TransactionDetail> findDetailsByTransactionId(Long transactionId);
}
