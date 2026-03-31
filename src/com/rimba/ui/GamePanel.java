package com.rimba.ui;

import com.rimba.core.GridManager;
import com.rimba.model.BurnHandledType;
import com.rimba.model.Tile;
import com.rimba.model.TileType;
import com.rimba.ui.TileInteractionListener;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {
    private static final int TILE_SIZE = 30;
    private final GridManager grid;
    private final TileInteractionListener listener;

    public GamePanel(GridManager grid, TileInteractionListener listener) {
        this.grid = grid;
        this.listener = listener;
        setPreferredSize(new Dimension(grid.getCols() * TILE_SIZE, grid.getRows() * TILE_SIZE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int col = e.getX() / TILE_SIZE;
                int row = e.getY() / TILE_SIZE;
                handleClick(row, col);
            }
        });
    }

    private void handleClick(int row, int col) {
        Tile tile = grid.getTile(row, col);
        if (tile == null) {
            return;
        }
        if (tile.isBurned() && !tile.isBurnedHandled()) {
            listener.onHandleBurn(row, col);
        } else if (tile.getType() == TileType.EMPTY) {
            listener.onPlant(row, col);
        } else if (tile.isReadyToHarvest()) {
            listener.onHarvest(row, col);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                drawTile(g, r, c);
            }
        }
    }

    private void drawTile(Graphics g, int row, int col) {
        Tile tile = grid.getTile(row, col);
        Color fill;
        TileType type = tile.getType();
        if (tile.isBurned()) {
            if (tile.isBurnedHandled()) {
                if (tile.getBurnHandledType() == BurnHandledType.FIREFIGHTER) {
                    fill = new Color(255, 140, 0);
                } else if (tile.getBurnHandledType() == BurnHandledType.RAIN) {
                    fill = new Color(135, 206, 235);
                } else {
                    fill = new Color(255, 215, 0);
                }
            } else {
                fill = new Color(178, 34, 34);
            }
        } else if (type == TileType.EMPTY) {
            fill = Color.LIGHT_GRAY;
        } else if (type == TileType.SAWIT) {
            fill = tile.isReadyToHarvest() ? new Color(34, 139, 34) : new Color(0, 100, 0);
        } else if (type == TileType.FIREBREAK) {
            fill = new Color(205, 133, 63);
        } else {
            fill = new Color(100, 149, 237);
        }
        g.setColor(fill);
        g.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }
}
