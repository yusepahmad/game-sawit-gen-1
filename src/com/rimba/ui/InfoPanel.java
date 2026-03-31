package com.rimba.ui;

import com.rimba.core.GameState;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;

public class InfoPanel extends JPanel {
    private final StatTile dayTile = new StatTile("🗓️ Hari");
    private final StatTile goldTile = new StatTile("💰 Gold");
    private final StatTile riskTile = new StatTile("🔥 Risk Score");
    private final StatTile reputationTile = new StatTile("⭐ Reputation");
    private final StatTile inventoryTile = new StatTile("🌾 Inventory");

    public InfoPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Statistik"));
        setOpaque(false);

        add(dayTile);
        add(goldTile);
        add(riskTile);
        add(reputationTile);
        add(inventoryTile);
    }

    public void update(GameState state) {
        dayTile.setValue(String.valueOf(state.getDay()));
        goldTile.setValue(state.getGold() + " G");
        riskTile.setValue(String.valueOf(state.getRiskScore()));
        reputationTile.setValue(String.valueOf(state.getReputation()));
        inventoryTile.setValue(state.getInventory() + " unit");
    }

    private static class StatTile extends JPanel {
        private final JLabel label = new JLabel();
        private final JLabel value = new JLabel();

        public StatTile(String name) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            label.setText("<html><body style='width:140px'>" + name + "</body></html>");
            value.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            value.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
            add(label);
            add(value);
        }

        public void setValue(String text) {
            value.setText(text);
        }
    }
}
