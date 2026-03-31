package com.rimba.core;

import com.rimba.model.BurnHandledType;
import com.rimba.model.Tile;
import com.rimba.model.TileType;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GridManager {
    private final int rows;
    private final int cols;
    private final Tile[][] tiles;
    private final Random random = new Random();

    public GridManager(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.tiles = new Tile[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = new Tile();
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Tile getTile(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return null;
        }
        return tiles[row][col];
    }

    public boolean plantTile(int row, int col) {
        Tile tile = getTile(row, col);
        if (tile == null) {
            return false;
        }
        if (tile.getType() == TileType.EMPTY) {
            tile.plant();
            return true;
        }
        return false;
    }

    public void advanceDay() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c].advanceDay();
                tiles[r][c].clearBurnState();
            }
        }
    }

    public int harvestReadyTiles() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].harvest()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int countReadyTiles() {
        int ready = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].isReadyToHarvest()) {
                    ready++;
                }
            }
        }
        return ready;
    }

    public int countByType(TileType type) {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].getType() == type) {
                    count++;
                }
            }
        }
        return count;
    }

    public int removeRandomPlanted(int maxRemovals) {
        List<Point> planted = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].getType() == TileType.SAWIT) {
                    planted.add(new Point(r, c));
                }
            }
        }
        if (planted.isEmpty()) {
            return 0;
        }

        int removals = Math.min(maxRemovals, planted.size());
        int removed = 0;
        for (int i = 0; i < removals; i++) {
            Point selected = planted.remove(random.nextInt(planted.size()));
            getTile(selected.x, selected.y).destroy();
            removed++;
        }
        return removed;
    }

    public void markBurnHandled(int row, int col, BurnHandledType type) {
        Tile tile = getTile(row, col);
        if (tile != null && tile.isBurned() && !tile.isBurnedHandled()) {
            tile.markBurnHandled(type);
        }
    }

    public void markAllBurnedHandled(BurnHandledType type) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Tile tile = tiles[r][c];
                if (tile.isBurned() && !tile.isBurnedHandled()) {
                    tile.markBurnHandled(type);
                }
            }
        }
    }

    public List<Point> getEmptyTiles(int limit) {
        List<Point> result = new ArrayList<>();
        for (int r = 0; r < rows && result.size() < limit; r++) {
            for (int c = 0; c < cols && result.size() < limit; c++) {
                if (tiles[r][c].getType() == TileType.EMPTY && !tiles[r][c].isBurned()) {
                    result.add(new Point(r, c));
                }
            }
        }
        return result;
    }
}
