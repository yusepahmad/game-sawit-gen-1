package com.rimba.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class GameFrame extends JFrame {
    public GameFrame(GamePanel gamePanel, ClockPanel clockPanel, InfoPanel infoPanel, ControlPanel controlPanel, NotificationPanel notificationPanel) {
        setTitle("Rimba dan Rupiah");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel eastPanel = new JPanel(new BorderLayout(4, 4));
        eastPanel.add(infoPanel, BorderLayout.NORTH);
        eastPanel.add(notificationPanel, BorderLayout.CENTER);
        eastPanel.setPreferredSize(new Dimension(220, 0));

        add(clockPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);
        add(controlPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }
}
