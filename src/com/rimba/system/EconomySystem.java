package com.rimba.system;

import com.rimba.core.GameState;

public class EconomySystem {
    private static final int BASE_PRICE = 120;
    private static final int DISASTER_COST = 80;

    public int collectIncome(int harvested) {
        return harvested * BASE_PRICE;
    }

    public int collectIncome(int harvested, double multiplier) {
        return (int) Math.round(harvested * BASE_PRICE * multiplier);
    }

    public void applyDisasterCost(GameState state) {
        state.addGold(-DISASTER_COST);
    }
}
