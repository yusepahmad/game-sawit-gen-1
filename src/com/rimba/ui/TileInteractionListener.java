package com.rimba.ui;

public interface TileInteractionListener {
    void onPlant(int row, int col);
    void onHarvest(int row, int col);
    void onHandleBurn(int row, int col);
}
