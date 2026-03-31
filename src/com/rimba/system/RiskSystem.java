package com.rimba.system;

import com.rimba.core.GridManager;
import com.rimba.model.TileType;

public class RiskSystem {
    private int currentRisk = 0;

    public void evaluate(GridManager grid) {
        int planted = grid.countByType(TileType.SAWIT);
        int firebreak = grid.countByType(TileType.FIREBREAK);
        currentRisk = Math.max(0, planted - firebreak);
    }

    public int getCurrentRisk() {
        return currentRisk;
    }
}
