package com.pospreloved.service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyReport {
    private LocalDate date;
    private long totalTransactions;
    private long itemsSold;
    private BigDecimal grossSales;

    public DailyReport(LocalDate date, long totalTransactions, long itemsSold, BigDecimal grossSales) {
        this.date = date;
        this.totalTransactions = totalTransactions;
        this.itemsSold = itemsSold;
        this.grossSales = grossSales;
    }

    public LocalDate getDate() { return date; }
    public long getTotalTransactions() { return totalTransactions; }
    public long getItemsSold() { return itemsSold; }
    public BigDecimal getGrossSales() { return grossSales; }
}
