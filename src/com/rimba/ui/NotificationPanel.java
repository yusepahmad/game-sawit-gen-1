package com.rimba.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Color;

public class NotificationPanel extends JPanel {
    private final JTextArea messageArea = new JTextArea(4, 18);

    public NotificationPanel() {
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Notifikasi"));
        setOpaque(false);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(messageArea.getFont().deriveFont(11f));
        messageArea.setText("🚜 Menunggu aksi...");
        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane);
    }

    public void setMessage(String message) {
        messageArea.setText("🗒️ " + message);
        messageArea.setCaretPosition(0);
    }
}
