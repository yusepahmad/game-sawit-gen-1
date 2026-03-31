package com.rimba.core;

public class GameState {
    private int day = 1;
    private int gold = 1000;
    private int reputation = 50;
    private int riskScore = 0;
    private String lastNotification = "Selamat datang di Rimba dan Rupiah";
    private int inventory = 0;
    private boolean raining = false;

    public int getDay() {
        return day;
    }

    public void incrementDay() {
        day++;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        gold = Math.max(0, gold + amount);
    }

    public int getInventory() {
        return inventory;
    }

    public void addInventory(int amount) {
        inventory = Math.max(0, inventory + amount);
    }

    public int takeInventory(int amount) {
        int actual = Math.min(amount, inventory);
        inventory -= actual;
        return actual;
    }

    public int getReputation() {
        return reputation;
    }

    public void addReputation(int amount) {
        reputation += amount;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = Math.max(0, riskScore);
    }

    public void modifyRisk(int delta) {
        setRiskScore(this.riskScore + delta);
    }

    public String getLastNotification() {
        return lastNotification;
    }

    public void setLastNotification(String lastNotification) {
        this.lastNotification = lastNotification;
    }

    public boolean isRaining() {
        return raining;
    }

    public void setRaining(boolean raining) {
        this.raining = raining;
    }
}
