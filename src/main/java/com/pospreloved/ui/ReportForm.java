package com.pospreloved.ui;

import com.pospreloved.service.ReportService;
import com.pospreloved.service.dto.DailyReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Component
public class ReportForm extends JFrame {

    private final ReportService reportService;

    private JSpinner dateSpinner;
    private JLabel lblTx;
    private JLabel lblItems;
    private JLabel lblGross;

    @Autowired
    public ReportForm(ReportService reportService) {
        super("Laporan Harian");
        this.reportService = reportService;
        initUI();
        loadToday();
    }

    private void initUI() {
        setSize(480, 260);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor ed = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(ed);
        JButton btnGenerate = new JButton("Generate");
        top.add(new JLabel("Tanggal:"));
        top.add(dateSpinner);
        top.add(btnGenerate);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(3, 2, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        lblTx = new JLabel("0");
        lblItems = new JLabel("0");
        lblGross = new JLabel("0");
        center.add(new JLabel("Jumlah Transaksi:"));
        center.add(lblTx);
        center.add(new JLabel("Item Terjual:"));
        center.add(lblItems);
        center.add(new JLabel("Penjualan Kotor:"));
        center.add(lblGross);
        add(center, BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> generate());
    }

    private void loadToday() {
        dateSpinner.setValue(new Date());
        generate();
    }

    private void generate() {
        Date d = (Date) dateSpinner.getValue();
        LocalDate date = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        DailyReport r = reportService.generateDaily(date);
        lblTx.setText(String.valueOf(r.getTotalTransactions()));
        lblItems.setText(String.valueOf(r.getItemsSold()));
        lblGross.setText(String.valueOf(r.getGrossSales()));
    }
}
