package com.pospreloved.ui.component;

import javax.swing.*;
import java.awt.*;

public class MenuButton extends JButton {

    public MenuButton(String text, String icon) {
        super("<html><center>" + icon + "<br>" + text + "</center></html>");
        setVerticalAlignment(SwingConstants.CENTER);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setFocusPainted(false);
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        // Set font for icon (first line)
        // Note: This is a simplified way. For complex HTML, a JEditorPane would be better.
        // The icon size is controlled by the overall font size set above.
    }
}
