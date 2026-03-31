package com.pospreloved.ui;

import com.pospreloved.entity.Item;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.service.ItemService;
import com.pospreloved.service.PosService;
import com.pospreloved.service.ReceiptService;
import com.pospreloved.service.SessionContext;
import com.pospreloved.service.dto.TransactionLineRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Component
public class POSForm extends JFrame {

    private final ItemService itemService;
    private final PosService posService;
    private final SessionContext sessionContext;
    private final ReceiptService receiptService;

    private JTable tblItems;
    private JTable tblCart;
    private DefaultTableModel modelItems;
    private DefaultTableModel modelCart;
    private JTextField txtSearch;
    private JLabel lblTotal;
    private JTextField txtPayment;
    private JButton btnCheckout;
    private JButton btnAdd;
    private JButton btnRemove;

    @Autowired
    public POSForm(ItemService itemService, PosService posService, SessionContext sessionContext, ReceiptService receiptService) {
        super("POS / Penjualan");
        this.itemService = itemService;
        this.posService = posService;
        this.sessionContext = sessionContext;
        this.receiptService = receiptService;
        initUI();
        loadItems("");
        updateTotal();
    }

    private void initUI() {
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 600));
        setLayout(new BorderLayout());

        // Colors & Fonts
        Color primaryColor = new Color(34, 40, 49);
        Color secondaryColor = new Color(238, 238, 238);
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font boldFont = new Font("Segoe UI", Font.BOLD, 16);

        getContentPane().setBackground(secondaryColor);

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(primaryColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("Point of Sale");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // Main Content Split Pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        splitPane.setBackground(secondaryColor);

        // Left Panel (Item List)
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Daftar Item Tersedia"));
        leftPanel.setBackground(secondaryColor);

        txtSearch = new JTextField();
        txtSearch.setFont(mainFont);
        JPanel searchPanel = new JPanel(new BorderLayout(5,5));
        searchPanel.add(new JLabel("Cari:"), BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        modelItems = new DefaultTableModel(new Object[]{"ID", "Nama", "Kategori", "Ukuran", "Kondisi", "Harga"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblItems = new JTable(modelItems);
        tblItems.setFont(mainFont);
        tblItems.setRowHeight(25);
        leftPanel.add(new JScrollPane(tblItems), BorderLayout.CENTER);
        splitPane.setLeftComponent(leftPanel);

        // Right Panel (Cart)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        rightPanel.setBackground(secondaryColor);

        modelCart = new DefaultTableModel(new Object[]{"ItemID", "Nama", "Harga", "Qty", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(modelCart);
        tblCart.setFont(mainFont);
        tblCart.setRowHeight(25);
        rightPanel.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnAdd = new JButton("Tambah >");
        btnRemove = new JButton("< Hapus");
        cartActions.add(btnAdd);
        cartActions.add(btnRemove);
        rightPanel.add(cartActions, BorderLayout.SOUTH);
        splitPane.setRightComponent(rightPanel);

        add(splitPane, BorderLayout.CENTER);

        // Footer Panel (Payment)
        JPanel footerPanel = new JPanel(new GridBagLayout());
        footerPanel.setBackground(new Color(220, 220, 220));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        txtPayment = new JTextField(15);
        txtPayment.setFont(boldFont);
        btnCheckout = new JButton("CHECKOUT");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnCheckout.setBackground(new Color(92, 184, 92));
        btnCheckout.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; footerPanel.add(new JLabel("Total Belanja:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; footerPanel.add(lblTotal, gbc);
        gbc.gridx = 0; gbc.gridy = 1; footerPanel.add(new JLabel("Jumlah Bayar:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; footerPanel.add(txtPayment, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 2; gbc.fill = GridBagConstraints.BOTH; footerPanel.add(btnCheckout, gbc);

        add(footerPanel, BorderLayout.SOUTH);

        // Listeners
        btnAdd.addActionListener(e -> addSelectedItem());
        btnRemove.addActionListener(e -> removeSelectedCartItem());
        btnCheckout.addActionListener(e -> checkout());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadItems(txtSearch.getText().trim()); }
            public void removeUpdate(DocumentEvent e) { loadItems(txtSearch.getText().trim()); }
            public void changedUpdate(DocumentEvent e) { loadItems(txtSearch.getText().trim()); }
        });
    }

    public void refreshData() {
        txtSearch.setText("");
        modelCart.setRowCount(0);
        txtPayment.setText("");
        loadItems("");
        updateTotal();
    }

    private void loadItems(String keyword) {
        modelItems.setRowCount(0);
        for (Item i : (keyword == null || keyword.isEmpty()) ? itemService.findAvailable() : itemService.searchByName(keyword)) {
            if (i.getStatus() != com.pospreloved.entity.ItemStatus.AVAILABLE) continue;
            modelItems.addRow(new Object[]{ i.getId(), i.getName(), i.getCategory(), i.getSize(), i.getCondition(), i.getPrice() });
        }
    }

    private void addSelectedItem() {
        int row = tblItems.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item di daftar kiri", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long itemId = Long.parseLong(String.valueOf(modelItems.getValueAt(row, 0)));
        // Prevent duplicates (preloved unique item)
        for (int r = 0; r < modelCart.getRowCount(); r++) {
            Long existing = Long.parseLong(String.valueOf(modelCart.getValueAt(r, 0)));
            if (Objects.equals(existing, itemId)) {
                JOptionPane.showMessageDialog(this, "Item sudah ada di keranjang", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        String name = String.valueOf(modelItems.getValueAt(row, 1));
        BigDecimal price = new BigDecimal(String.valueOf(modelItems.getValueAt(row, 5)));
        int qty = 1; // preloved unique item: qty 1
        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));
        modelCart.addRow(new Object[]{ itemId, name, price, qty, subtotal });
        updateTotal();
    }

    private void removeSelectedCartItem() {
        int row = tblCart.getSelectedRow();
        if (row >= 0) {
            modelCart.removeRow(row);
            updateTotal();
        }
    }

    @SuppressWarnings("deprecation")
    private void updateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int r = 0; r < modelCart.getRowCount(); r++) {
            BigDecimal subtotal = new BigDecimal(String.valueOf(modelCart.getValueAt(r, 4)));
            total = total.add(subtotal);
        }
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        lblTotal.setText(currencyFormat.format(total));
    }

    private void checkout() {
        try {
            if (modelCart.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Keranjang kosong", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            BigDecimal total = BigDecimal.ZERO;
            List<TransactionLineRequest> lines = new ArrayList<>();
            for (int r = 0; r < modelCart.getRowCount(); r++) {
                Long itemId = Long.parseLong(String.valueOf(modelCart.getValueAt(r, 0)));
                int qty = Integer.parseInt(String.valueOf(modelCart.getValueAt(r, 3)));
                BigDecimal subtotal = new BigDecimal(String.valueOf(modelCart.getValueAt(r, 4)));
                total = total.add(subtotal);
                lines.add(new TransactionLineRequest(itemId, qty));
            }

            BigDecimal payment;
            try {
                payment = new BigDecimal(txtPayment.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Masukkan nominal bayar yang valid", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Long userId = Optional.ofNullable(sessionContext.getCurrentUser())
                    .map(u -> u.getId())
                    .orElseThrow(() -> new IllegalStateException("Session user kosong"));

            TransactionHeader header = posService.checkout(userId, lines, payment);

            // Show success dialog with print option
            showSuccessDialog(header);

            // Reset cart and refresh items
            modelCart.setRowCount(0);
            txtPayment.setText("");
            loadItems(txtSearch.getText().trim());
            updateTotal();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("deprecation")
    private void showSuccessDialog(TransactionHeader header) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String summaryText = String.format(
            "<html><b>Transaksi Berhasil!</b><br><br>" +
            "Invoice: %s<br>" +
            "Total: %s<br>" +
            "Bayar: %s<br>" +
            "Kembali: %s</html>",
            header.getInvoiceNumber(),
            currencyFormat.format(header.getTotal()),
            currencyFormat.format(header.getPayment()),
            currencyFormat.format(header.getChangeAmount())
        );
        panel.add(new JLabel(summaryText), BorderLayout.CENTER);

        JButton btnPrint = new JButton("Cetak Struk");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));

        Object[] options = {btnPrint, "Tutup"};

        int result = JOptionPane.showOptionDialog(
            this,
            panel,
            "Checkout Berhasil",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[1]
        );

        if (result == 0) { // Print button was clicked
            try {
                File receiptPdf = receiptService.generateReceipt(header);
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(receiptPdf);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal membuka PDF. Desktop API tidak didukung.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal membuat atau membuka struk PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
