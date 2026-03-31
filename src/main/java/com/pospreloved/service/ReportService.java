package com.pospreloved.service;

import com.pospreloved.service.dto.DailyReport;

import java.time.LocalDate;

public interface ReportService {
    DailyReport generateDaily(LocalDate date);
}
