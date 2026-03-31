package com.pospreloved.service.impl;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.repository.TransactionRepository;
import com.pospreloved.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionHeader> findAll() {
        return transactionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionHeader> findByDate(LocalDate date) {
        return transactionRepository.findByDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionHeader> findByInvoice(String invoice) {
        return transactionRepository.findByInvoice(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDetail> findDetails(Long transactionId) {
        return transactionRepository.findDetailsByTransactionId(transactionId);
    }
}
