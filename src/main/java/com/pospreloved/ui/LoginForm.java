package com.pospreloved.ui;

import com.pospreloved.entity.Role;
import com.pospreloved.entity.User;
import com.pospreloved.service.AuthService;
import com.pospreloved.service.SessionContext;
import com.pospreloved.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class LoginForm extends JFrame {

    private final AuthService authService;
    private final UserService userService;
    private final SessionContext sessionContext;

    @Autowired
    private ApplicationContext applicationContext;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCreateOwner;

    @Autowired
    public LoginForm(AuthService authService, UserService userService, SessionContext sessionContext) {
        super("Login - POS Preloved");
        this.authService = authService;
        this.userService = userService;
        this.sessionContext = sessionContext;
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 450);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Colors
        Color primaryColor = new Color(34, 40, 49);
        Color secondaryColor = new Color(238, 238, 238);
        Color accentColor = new Color(0, 173, 181);

        // Left Panel (Branding)
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(primaryColor);
        leftPanel.setLayout(new GridBagLayout());
        JLabel appName = new JLabel("<html><div style='text-align: center;'>POS<br>Preloved<br>Fashion</div></html>");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 48));
        appName.setForeground(Color.WHITE);
        leftPanel.add(appName);

        // Right Panel (Login Form)
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(secondaryColor);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblLogin = new JLabel("User Login");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogin.setForeground(primaryColor);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnLogin = new JButton("Login");
        btnLogin.setBackground(accentColor);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        btnCreateOwner = new JButton("<html><u>Buat Akun Owner (Pertama Kali)</u></html>");
        btnCreateOwner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCreateOwner.setBorder(BorderFactory.createEmptyBorder());
        btnCreateOwner.setContentAreaFilled(false);
        btnCreateOwner.setCursor(new Cursor(Cursor.HAND_CURSOR));

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.NONE; rightPanel.add(lblLogin, gbc);
        gbc.gridy++; // add extra space
        gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; rightPanel.add(lblUsername, gbc);
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; rightPanel.add(txtUsername, gbc);
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; rightPanel.add(lblPassword, gbc);
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; rightPanel.add(txtPassword, gbc);
        gbc.gridy++; // add extra space
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; rightPanel.add(btnLogin, gbc);
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER; rightPanel.add(btnCreateOwner, gbc);

        add(leftPanel);
        add(rightPanel);

        // Listeners
        btnLogin.addActionListener(e -> doLogin());
        txtUsername.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
        btnCreateOwner.addActionListener(e -> doCreateOwner());

        SwingUtilities.invokeLater(this::refreshFirstRunState);
    }

    private void refreshFirstRunState() {
        boolean firstRun = userService.count() == 0;
        btnCreateOwner.setVisible(firstRun);
    }

    private void doLogin() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username/Password wajib diisi", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        authService.login(u, p).ifPresentOrElse(this::openDashboard, () ->
                JOptionPane.showMessageDialog(this, "Login gagal", "Error", JOptionPane.ERROR_MESSAGE)
        );
    }

    private void openDashboard(User user) {
        sessionContext.setCurrentUser(user);
        setVisible(false);
        dispose();
        if (user.getRole() == Role.OWNER) {
            DashboardOwner d = applicationContext.getBean(DashboardOwner.class);
            d.setLocationRelativeTo(null);
            d.setVisible(true);
        } else {
            DashboardStaff d = applicationContext.getBean(DashboardStaff.class);
            d.setLocationRelativeTo(null);
            d.setVisible(true);
        }
    }

    private void doCreateOwner() {
        JTextField fUser = new JTextField();
        JPasswordField fPass = new JPasswordField();
        JTextField fName = new JTextField();
        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.add(new JLabel("Username")); p.add(fUser);
        p.add(new JLabel("Password")); p.add(fPass);
        p.add(new JLabel("Nama Lengkap")); p.add(fName);
        int ok = JOptionPane.showConfirmDialog(this, p, "Buat Akun OWNER", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                if (fUser.getText().trim().isEmpty() || fPass.getPassword().length == 0 || fName.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Semua field wajib diisi", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                userService.createUser(fUser.getText().trim(), new String(fPass.getPassword()), fName.getText().trim(), Role.OWNER);
                JOptionPane.showMessageDialog(this, "Akun OWNER berhasil dibuat", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshFirstRunState();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
