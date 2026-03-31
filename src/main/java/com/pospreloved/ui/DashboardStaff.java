package com.pospreloved.ui;

import com.pospreloved.entity.User;
import com.pospreloved.service.SessionContext;
import com.pospreloved.ui.component.MenuButton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class DashboardStaff extends JFrame {

    private final SessionContext sessionContext;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    public DashboardStaff(SessionContext sessionContext) {
        super("Dashboard STAFF - POS Preloved");
        this.sessionContext = sessionContext;
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 450);
        setResizable(false);
        setLayout(new BorderLayout());

        // Colors
        Color primaryColor = new Color(34, 40, 49);
        Color secondaryColor = new Color(238, 238, 238);

        getContentPane().setBackground(secondaryColor);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(primaryColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel lblWelcome = new JLabel("", SwingConstants.LEFT);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblWelcome.setForeground(Color.WHITE);
        headerPanel.add(lblWelcome, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setBackground(new Color(217, 83, 79));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main Menu Panel (fewer items for Staff)
        JPanel menuPanel = new JPanel(new GridLayout(1, 2, 25, 25));
        menuPanel.setBackground(secondaryColor);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        MenuButton btnPos = new MenuButton("POS / Penjualan", "🛒");
        MenuButton btnTx = new MenuButton("Riwayat Transaksi", "📜");

        menuPanel.add(btnPos);
        menuPanel.add(btnTx);

        add(menuPanel, BorderLayout.CENTER);

        // Action Listeners
        btnPos.addActionListener(e -> open(POSForm.class));
        btnTx.addActionListener(e -> open(TransactionHistoryForm.class));
        btnLogout.addActionListener(e -> logout());

        // Set user name
        SwingUtilities.invokeLater(() -> {
            User u = sessionContext.getCurrentUser();
            String name = (u != null ? u.getName() : "");
            lblWelcome.setText("Selamat Datang, " + name + " (Staff)");
        });
    }

    private <T extends JFrame> void open(Class<T> clazz) {
        T form = applicationContext.getBean(clazz);

        // Special handling for POSForm to refresh data on open
        if (form instanceof POSForm) {
            ((POSForm) form).refreshData();
        }

        form.setLocationRelativeTo(this);
        form.setVisible(true);
    }

    private void logout() {
        sessionContext.clear();
        setVisible(false);
        dispose();
        LoginForm login = applicationContext.getBean(LoginForm.class);
        login.setLocationRelativeTo(null);
        login.setVisible(true);
    }
}
