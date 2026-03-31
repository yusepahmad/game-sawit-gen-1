package com.rimba.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

public class ControlPanel extends JPanel {
    private final JLabel dayLabel = new JLabel("Hari 1");
    private final JButton nextDayButton = new JButton("Next Day ▶");
    private final JButton sellButton = new JButton("Jual Stok 💰");
    private final JButton harvestHelpButton = new JButton("Bantu Panen 🌾");
    private final JButton sellHelpButton = new JButton("Bantu Jual 📦");
    private final JToggleButton autoHarvestToggle = new JToggleButton("Auto Panen");
    private final JToggleButton autoSellToggle = new JToggleButton("Auto Jual");
    private final JToggleButton autoModeToggle = new JToggleButton("Mode Real-time");
    private final JToggleButton plantAssistToggle = new JToggleButton("Bantu Tanam");

    public ControlPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        add(dayLabel);
        add(nextDayButton);
        add(sellButton);
        add(harvestHelpButton);
        add(sellHelpButton);
        add(autoHarvestToggle);
        add(autoSellToggle);
        add(plantAssistToggle);
        add(autoModeToggle);
    }

    public void setNextDayAction(ActionListener listener) {
        nextDayButton.addActionListener(listener);
    }

    public void setSellAction(ActionListener listener) {
        sellButton.addActionListener(listener);
    }

    public void setHarvestHelpAction(ActionListener listener) {
        harvestHelpButton.addActionListener(listener);
    }

    public void setSellHelpAction(ActionListener listener) {
        sellHelpButton.addActionListener(listener);
    }

    public void setAutoHarvestAction(ActionListener listener) {
        autoHarvestToggle.addActionListener(listener);
    }

    public void setAutoSellAction(ActionListener listener) {
        autoSellToggle.addActionListener(listener);
    }

    public void setPlantAssistAction(ActionListener listener) {
        plantAssistToggle.addActionListener(listener);
    }

    public void setAutoModeAction(ActionListener listener) {
        autoModeToggle.addActionListener(listener);
    }

    public void setDay(int day) {
        dayLabel.setText("Hari " + day);
    }

    public boolean isAutoHarvestOn() {
        return autoHarvestToggle.isSelected();
    }

    public void setAutoHarvestSelected(boolean selected) {
        autoHarvestToggle.setSelected(selected);
        autoHarvestToggle.setText(selected ? "Auto Panen ON" : "Auto Panen");
    }

    public boolean isAutoSellOn() {
        return autoSellToggle.isSelected();
    }

    public void setAutoSellSelected(boolean selected) {
        autoSellToggle.setSelected(selected);
        autoSellToggle.setText(selected ? "Auto Jual ON" : "Auto Jual");
    }

    public boolean isAutoModeOn() {
        return autoModeToggle.isSelected();
    }

    public void setAutoModeSelected(boolean selected) {
        autoModeToggle.setSelected(selected);
        autoModeToggle.setText(selected ? "Real-time ON" : "Mode Real-time");
    }

    public boolean isPlantAssistOn() {
        return plantAssistToggle.isSelected();
    }

    public void setPlantAssistSelected(boolean selected) {
        plantAssistToggle.setSelected(selected);
        plantAssistToggle.setText(selected ? "Bantu Tanam ON" : "Bantu Tanam");
    }

    public void setNextDayEnabled(boolean enabled) {
        nextDayButton.setEnabled(enabled);
    }

    public void lockControls() {
        nextDayButton.setEnabled(false);
        sellButton.setEnabled(false);
        harvestHelpButton.setEnabled(false);
        sellHelpButton.setEnabled(false);
        autoModeToggle.setEnabled(false);
        plantAssistToggle.setEnabled(false);
        autoHarvestToggle.setEnabled(false);
        autoSellToggle.setEnabled(false);
    }
}
