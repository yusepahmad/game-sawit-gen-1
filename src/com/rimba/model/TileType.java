package com.rimba.model;

public enum TileType {
    EMPTY(0),
    SAWIT(3),
    FIREBREAK(0),
    VEGETATION(0);

    private final int growTime;

    TileType(int growTime) {
        this.growTime = growTime;
    }

    public int getGrowTime() {
        return growTime;
    }

    public boolean isHarvestable() {
        return this == SAWIT;
    }
}
