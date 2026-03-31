package com.pospreloved;

import com.formdev.flatlaf.FlatLightLaf;
import com.pospreloved.config.AppConfig;
import com.pospreloved.ui.LoginForm;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.swing.*;

public class App {
    @SuppressWarnings("resource")
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ignored) { }

        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
        ctx.registerShutdownHook();

        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = ctx.getBean(LoginForm.class);
            loginForm.setLocationRelativeTo(null);
            loginForm.setVisible(true);
        });
    }
}
