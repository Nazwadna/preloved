package com.pospreloved.service;

import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.service.dto.TransactionLineRequest;

import java.math.BigDecimal;
import java.util.List;

public interface PosService {
    TransactionHeader checkout(Long userId, List<TransactionLineRequest> lines, BigDecimal payment);
}
