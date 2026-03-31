package com.pospreloved.service.impl;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.repository.TransactionRepository;
import com.pospreloved.service.ReportService;
import com.pospreloved.service.dto.DailyReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;

    @Autowired
    public ReportServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DailyReport generateDaily(LocalDate date) {
        List<TransactionHeader> headers = transactionRepository.findByDate(date);
        long txCount = headers.size();
        long itemsSold = 0L;
        BigDecimal gross = BigDecimal.ZERO;
        for (TransactionHeader h : headers) {
            gross = gross.add(h.getTotal());
            List<TransactionDetail> details = transactionRepository.findDetailsByTransactionId(h.getId());
            for (TransactionDetail d : details) {
                itemsSold += d.getQty();
            }
        }
        return new DailyReport(date, txCount, itemsSold, gross);
    }
}
