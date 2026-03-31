package com.rimba.model;

public class Tile {
    private TileType type;
    private int remainingGrowDays;
    private boolean readyToHarvest;
    private boolean burned;
    private BurnHandledType handledType;

    public Tile() {
        this.type = TileType.EMPTY;
        this.remainingGrowDays = 0;
        this.readyToHarvest = false;
        this.burned = false;
        this.handledType = BurnHandledType.NONE;
    }

    public TileType getType() {
        return type;
    }

    public boolean isReadyToHarvest() {
        return readyToHarvest;
    }

    public void plant() {
        if (type == TileType.EMPTY) {
            this.type = TileType.SAWIT;
            this.remainingGrowDays = TileType.SAWIT.getGrowTime();
            this.readyToHarvest = false;
            this.burned = false;
            this.handledType = BurnHandledType.NONE;
        }
    }

    public void advanceDay() {
        if (type == TileType.SAWIT && !readyToHarvest) {
            remainingGrowDays = Math.max(0, remainingGrowDays - 1);
            if (remainingGrowDays == 0) {
                readyToHarvest = true;
            }
        }
    }

    public void clearBurnState() {
        burned = false;
        handledType = BurnHandledType.NONE;
    }

    public boolean harvest() {
        if (readyToHarvest) {
            reset();
            return true;
        }
        return false;
    }

    public void destroy() {
        markBurned();
        reset();
    }

    public void markBurned() {
        burned = true;
        handledType = BurnHandledType.NONE;
    }

    public boolean isBurned() {
        return burned;
    }

    public boolean isBurnedHandled() {
        return handledType != BurnHandledType.NONE;
    }

    public void markBurnHandled(BurnHandledType type) {
        if (burned && type != BurnHandledType.NONE) {
            handledType = type;
        }
    }

    public BurnHandledType getBurnHandledType() {
        return handledType;
    }

    public void setType(TileType type) {
        this.type = type;
        this.readyToHarvest = false;
        this.remainingGrowDays = type.getGrowTime();
    }

    public void reset() {
        this.type = TileType.EMPTY;
        this.remainingGrowDays = 0;
        this.readyToHarvest = false;
        this.handledType = BurnHandledType.NONE;
    }
}
