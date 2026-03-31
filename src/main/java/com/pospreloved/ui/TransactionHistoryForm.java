package com.pospreloved.ui;

import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
public class TransactionHistoryForm extends JFrame {

    private final TransactionService transactionService;

    private JTable table;
    private DefaultTableModel model;
    private JSpinner dateSpinner;
    private JTextField txtInvoice;

    @Autowired
    public TransactionHistoryForm(TransactionService transactionService) {
        super("Riwayat Transaksi");
        this.transactionService = transactionService;
        initUI();
        loadToday();
    }

    private void initUI() {
        setSize(900, 520);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);
        JButton btnFilterDate = new JButton("Filter Tanggal");
        txtInvoice = new JTextField(16);
        JButton btnFilterInv = new JButton("Cari Invoice");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDetail = new JButton("Detail");

        top.add(new JLabel("Tanggal:"));
        top.add(dateSpinner);
        top.add(btnFilterDate);
        top.add(new JLabel("Invoice:"));
        top.add(txtInvoice);
        top.add(btnFilterInv);
        top.add(btnRefresh);
        top.add(btnDetail);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID","Invoice","Tanggal","Kasir","Total","Bayar","Kembali"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnFilterDate.addActionListener(e -> filterByDate());
        btnFilterInv.addActionListener(e -> filterByInvoice());
        btnRefresh.addActionListener(e -> loadToday());
        btnDetail.addActionListener(e -> showDetails());
    }

    private void loadToday() {
        dateSpinner.setValue(new Date());
        filterByDate();
    }

    private void filterByDate() {
        Date d = (Date) dateSpinner.getValue();
        LocalDate date = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        List<TransactionHeader> list = transactionService.findByDate(date);
        reloadTable(list);
    }

    private void filterByInvoice() {
        String inv = txtInvoice.getText().trim();
        if (inv.isEmpty()) { loadToday(); return; }
        transactionService.findByInvoice(inv)
                .map(List::of)
                .ifPresentOrElse(this::reloadTable, () -> {
                    model.setRowCount(0);
                    JOptionPane.showMessageDialog(this, "Invoice tidak ditemukan", "Info", JOptionPane.INFORMATION_MESSAGE);
                });
    }

    private void reloadTable(List<TransactionHeader> list) {
        model.setRowCount(0);
        for (TransactionHeader h : list) {
            model.addRow(new Object[]{ h.getId(), h.getInvoiceNumber(), h.getDateTime(), h.getUser().getName(), h.getTotal(), h.getPayment(), h.getChangeAmount() });
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long txId = Long.parseLong(String.valueOf(model.getValueAt(row, 0)));
        List<TransactionDetail> details = transactionService.findDetails(txId);
        DefaultTableModel m = new DefaultTableModel(new Object[]{"Item","Harga","Qty","Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (TransactionDetail d : details) {
            m.addRow(new Object[]{ d.getItem().getName(), d.getPrice(), d.getQty(), d.getSubtotal() });
        }
        JTable t = new JTable(m);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(640, 240));
        JOptionPane.showMessageDialog(this, sp, "Detail Transaksi", JOptionPane.PLAIN_MESSAGE);
    }
}
