package com.rimba.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.GridLayout;

public class ClockPanel extends JPanel {
    private static final int MINUTES_PER_DAY = 24 * 60;
    private final JLabel timeLabel = new JLabel();
    private final JLabel countdownLabel = new JLabel();
    private final JLabel phaseLabel = new JLabel();

    public ClockPanel() {
        setLayout(new GridLayout(1, 3));
        setBorder(BorderFactory.createTitledBorder("Waktu"));
        timeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        countdownLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        phaseLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        add(timeLabel);
        add(countdownLabel);
        add(phaseLabel);
        updateClock(0);
    }

    public void updateClock(int minutes) {
        int hour = (minutes / 60) % 24;
        int minute = minutes % 60;
        timeLabel.setText(String.format("Jam %02d:%02d", hour, minute));
        int remaining = MINUTES_PER_DAY - minutes;
        if (remaining < 0) {
            remaining = 0;
        }
        int rh = remaining / 60;
        int rm = remaining % 60;
        countdownLabel.setText(String.format("Next day dalam %02dh %02dm", rh, rm));
        phaseLabel.setText(hour >= 6 && hour < 18 ? "Siang" : "Malam");
    }
}
