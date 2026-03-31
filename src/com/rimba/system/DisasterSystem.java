package com.rimba.system;

import com.rimba.core.GridManager;
import com.rimba.core.GameState;

import java.util.Random;

public class DisasterSystem {
    private final Random random = new Random();
    private static final int RISK_THRESHOLD = 12;

    public boolean attemptDisaster(GridManager grid, GameState state, EconomySystem economy) {
        int risk = state.getRiskScore();
        if (risk < RISK_THRESHOLD) {
            return false;
        }
        int chance = Math.min(60, risk * 3);
        if (random.nextInt(100) >= chance) {
            return false;
        }
        int destroyed = grid.removeRandomPlanted(Math.max(1, risk / 5 + 1));
        if (destroyed > 0) {
            economy.applyDisasterCost(state);
            state.addReputation(-2);
            state.setLastNotification("Disaster: Kebakaran menghancurkan " + destroyed + " sawit.");
            return true;
        }
        return false;
    }
}
