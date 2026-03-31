package com.rimba.core;

import com.rimba.model.Tile;
import com.rimba.system.DisasterSystem;
import com.rimba.system.EconomySystem;
import com.rimba.model.BurnHandledType;
import com.rimba.system.FirefighterEventSystem;
import com.rimba.system.FirefighterResponse;
import com.rimba.system.GardenerResult;
import com.rimba.system.GardenerSaleResult;
import com.rimba.system.GardenerService;
import com.rimba.system.RiskSystem;
import com.rimba.system.WeatherSystem;
import com.rimba.ui.ClockPanel;
import com.rimba.ui.ClockPanel;
import com.rimba.ui.ControlPanel;
import com.rimba.ui.GameFrame;
import com.rimba.ui.GamePanel;
import com.rimba.ui.InfoPanel;
import com.rimba.ui.NotificationPanel;
import com.rimba.ui.TileInteractionListener;
import javax.swing.Timer;
import java.awt.Point;

public class GameController implements TileInteractionListener {
    private static final int ROWS = 20;
    private static final int COLS = 20;
    private static final double RAIN_PRICE_MULTIPLIER = 0.7;
    private static final int AUTO_INTERVAL_MS = 4000;
    private static final int PLANT_HELP_COST = 30;
    private static final int CLOCK_TICK_MS = 1000;
    private static final int MINUTES_PER_TICK = 60;
    private static final int MINUTES_PER_DAY = 24 * 60;

    private final GridManager gridManager;
    private final GameState gameState;
    private final EconomySystem economySystem;
    private final RiskSystem riskSystem;
    private final DisasterSystem disasterSystem;
    private final FirefighterEventSystem firefighterEventSystem;

    private final GamePanel gamePanel;
    private final InfoPanel infoPanel;
    private final ControlPanel controlPanel;
    private final NotificationPanel notificationPanel;
    private final ClockPanel clockPanel;
    private final GameFrame frame;
    private final GardenerService gardenerService;
    private final WeatherSystem weatherSystem;
    private final Timer autoTimer;
    private final Timer clockTimer;
    private int clockMinutes = 0;
    private boolean dayInProgress = false;
    private boolean autoHarvestEnabled = false;
    private boolean autoSellEnabled = false;

    public GameController() {
        this.gridManager = new GridManager(ROWS, COLS);
        this.gameState = new GameState();
        this.economySystem = new EconomySystem();
        this.riskSystem = new RiskSystem();
        this.disasterSystem = new DisasterSystem();
        this.firefighterEventSystem = new FirefighterEventSystem();
        this.weatherSystem = new WeatherSystem();
        this.autoTimer = new Timer(AUTO_INTERVAL_MS, e -> nextDay());
        this.autoTimer.setRepeats(true);
        this.clockTimer = new Timer(CLOCK_TICK_MS, e -> tickClock());

        this.gardenerService = new GardenerService();
        this.gamePanel = new GamePanel(gridManager, this);
        this.infoPanel = new InfoPanel();
        this.controlPanel = new ControlPanel();
        this.notificationPanel = new NotificationPanel();
        this.clockPanel = new ClockPanel();
        this.frame = new GameFrame(gamePanel, clockPanel, infoPanel, controlPanel, notificationPanel);

        controlPanel.setNextDayAction(e -> nextDay());
        controlPanel.setSellAction(e -> sellInventory());
        controlPanel.setHarvestHelpAction(e -> requestHarvestHelp());
        controlPanel.setSellHelpAction(e -> requestSellHelp());
        controlPanel.setAutoModeAction(e -> toggleAutoMode(controlPanel.isAutoModeOn()));
        controlPanel.setPlantAssistAction(e -> togglePlantAssist(controlPanel.isPlantAssistOn()));
        controlPanel.setAutoHarvestAction(e -> setAutoHarvest(controlPanel.isAutoHarvestOn()));
        controlPanel.setAutoSellAction(e -> setAutoSell(controlPanel.isAutoSellOn()));
        infoPanel.update(gameState);
    }

    public void start() {
        clockTimer.start();
        frame.setVisible(true);
    }

    private void nextDay() {
        if (dayInProgress) {
            return;
        }
        dayInProgress = true;
        try {
            if (gameState.getGold() <= 0) {
                handleGameOver();
                return;
            }

            gameState.incrementDay();
        gridManager.advanceDay();
        String autoPlantMsg = performAutoPlant();

            riskSystem.evaluate(gridManager);
            int riskValue = riskSystem.getCurrentRisk();

            boolean rain = weatherSystem.checkRain();
            gameState.setRaining(rain);
            if (rain) {
                riskValue = Math.max(0, riskValue - 3);
                gridManager.markAllBurnedHandled(BurnHandledType.RAIN);
                gameState.setLastNotification("Hujan turun, kebakaran mereda.");
            }
            gameState.setRiskScore(riskValue);

            StringBuilder summary = new StringBuilder();
            summary.append("🌤️ Hari ")
                    .append(gameState.getDay())
                    .append(" selesai. Inventory: ")
                    .append(gameState.getInventory())
                    .append(" unit.");

            if (rain) {
                summary.append(" 🌧️ Hujan turun, kebakaran mereda. Pemadam tidak dipanggil.");
            } else {
            boolean disaster = disasterSystem.attemptDisaster(gridManager, gameState, economySystem);
            if (disaster) {
                summary.append(" 🔥 ").append(gameState.getLastNotification());
                FirefighterResponse firefighterResult = firefighterEventSystem.promptHelp(frame, gameState);
                summary.append(" 🤝 ").append(firefighterResult.getMessage());
                if (firefighterResult.getHandledType() != BurnHandledType.NONE) {
                    gridManager.markAllBurnedHandled(firefighterResult.getHandledType());
                }
            } else {
                summary.append(" ✅ Tidak ada disaster hari ini.");
                gameState.setLastNotification("Hari " + gameState.getDay() + " aman.");
            }
        }

        if (autoPlantMsg != null) {
            summary.append(" ").append(autoPlantMsg);
        }

        if (autoHarvestEnabled) {
            String autoHarvestMsg = performHarvestAssist(true);
            if (autoHarvestMsg != null) {
                summary.append(" ").append(autoHarvestMsg);
            }
        }

        if (autoSellEnabled) {
            String autoSellMsg = performSellAssist(true);
            if (autoSellMsg != null) {
                summary.append(" ").append(autoSellMsg);
            }
        }

            infoPanel.update(gameState);
            notificationPanel.setMessage(summary.toString());
        controlPanel.setDay(gameState.getDay());
        gamePanel.repaint();
        resetClock();

        if (gameState.getGold() <= 0) {
            handleGameOver();
        }
        } finally {
            dayInProgress = false;
        }
    }

    private void sellInventory() {
        int stock = gameState.getInventory();
        if (stock == 0) {
            notificationPanel.setMessage("Tidak ada stok untuk dijual.");
            return;
        }
        double weatherMultiplier = gameState.isRaining() ? RAIN_PRICE_MULTIPLIER : 1.0;
        int income = economySystem.collectIncome(stock, weatherMultiplier);
        int sold = gameState.takeInventory(stock);
        gameState.addGold(income);
        infoPanel.update(gameState);
        notificationPanel.setMessage("💸 Jual " + sold + " unit sawit, +"
                + income + " gold"
                + (weatherMultiplier < 1.0 ? " (harga turun karena hujan)" : ""));
        controlPanel.setDay(gameState.getDay());
        gamePanel.repaint();
    }

    private String performHarvestAssist(boolean auto) {
        GardenerResult result = gardenerService.prepareHarvest(gridManager);
        if (result.getHarvested() == 0) {
            String msg = "🌾 " + result.getMessage();
            if (!auto) {
                notificationPanel.setMessage(msg);
            }
            return auto ? null : msg;
        }
        if (gameState.getGold() < result.getCost()) {
            String msg = "🧑‍🌾 Gold tidak cukup untuk bantuan panen.";
            if (!auto) {
                notificationPanel.setMessage(msg);
            }
            return auto ? null : msg;
        }
        gameState.addGold(-result.getCost());
        int harvested = gridManager.harvestReadyTiles();
        gameState.addInventory(harvested);
        infoPanel.update(gameState);
        String msg = "🌾 " + result.getMessage();
        if (!auto) {
            notificationPanel.setMessage(msg);
        }
        return msg;
    }

    private String performSellAssist(boolean auto) {
        int stock = gameState.getInventory();
        if (stock == 0) {
            String msg = "📦 Tidak ada stok untuk dijual lewat tukang kebun.";
            if (!auto) {
                notificationPanel.setMessage(msg);
            }
            return auto ? null : msg;
        }
        double weatherMultiplier = gameState.isRaining() ? RAIN_PRICE_MULTIPLIER : 1.0;
        GardenerSaleResult saleResult = gardenerService.sellWithDiscount(stock, economySystem, weatherMultiplier);
        int sold = gameState.takeInventory(stock);
        gameState.addGold(saleResult.getIncome());
        infoPanel.update(gameState);
        String msg = "📦 " + saleResult.getMessage() + " (terjual " + sold + ")";
        if (!auto) {
            notificationPanel.setMessage(msg + (weatherMultiplier < 1.0 ? " - harga turun karena hujan" : ""));
        }
        return msg;
    }

    private String performAutoPlant() {
        if (!controlPanel.isPlantAssistOn()) {
            return null;
        }
        int planted = 0;
        StringBuilder description = new StringBuilder();
        for (Point pos : gridManager.getEmptyTiles(5)) {
            if (gameState.getGold() < PLANT_HELP_COST) {
                break;
            }
            if (gridManager.plantTile(pos.x, pos.y)) {
                gameState.addGold(-PLANT_HELP_COST);
                planted++;
                if (description.length() > 0) {
                    description.append(", ");
                }
                description.append("(").append(pos.x).append(",").append(pos.y).append(")");
            }
        }
        if (planted == 0) {
            return null;
        }
        infoPanel.update(gameState);
        return "🌱 Tukang kebun menanam " + planted + " tile otomatis " + description + ".";
    }

    private void requestHarvestHelp() {
        performHarvestAssist(false);
    }

    private void requestSellHelp() {
        performSellAssist(false);
    }

    private void toggleAutoMode(boolean enabled) {
        if (enabled) {
            if (!autoTimer.isRunning()) {
                autoTimer.start();
            }
        } else {
            if (autoTimer.isRunning()) {
                autoTimer.stop();
            }
        }
        controlPanel.setAutoModeSelected(enabled);
        controlPanel.setNextDayEnabled(!enabled);
    }

    private void handleGameOver() {
        controlPanel.lockControls();
        notificationPanel.setMessage("Game Over: gold habis.");
        toggleAutoMode(false);
    }

    private void togglePlantAssist(boolean enabled) {
        controlPanel.setPlantAssistSelected(enabled);
        notificationPanel.setMessage(enabled
                ? "🧑‍🌾 Tukang kebun siap membantu tanam (biaya " + PLANT_HELP_COST + " gold per tile)."
                : "🧑‍🌾 Bantuan tanam dimatikan.");
    }

    private void setAutoHarvest(boolean enabled) {
        autoHarvestEnabled = enabled;
        controlPanel.setAutoHarvestSelected(enabled);
        notificationPanel.setMessage(enabled
                ? "🛠️ Auto panen aktif (tukang kebun akan bantu setiap hari)."
                : "🛠️ Auto panen dimatikan.");
    }

    private void setAutoSell(boolean enabled) {
        autoSellEnabled = enabled;
        controlPanel.setAutoSellSelected(enabled);
        notificationPanel.setMessage(enabled
                ? "🛠️ Auto jual aktif (stok akan dijual otomatis tiap hari)."
                : "🛠️ Auto jual dimatikan.");
    }

    private void tickClock() {
        clockMinutes = (clockMinutes + MINUTES_PER_TICK) % MINUTES_PER_DAY;
        clockPanel.updateClock(clockMinutes);
    }

    private void resetClock() {
        clockMinutes = 0;
        clockPanel.updateClock(clockMinutes);
    }

    @Override
    public void onHandleBurn(int row, int col) {
        gridManager.markBurnHandled(row, col, BurnHandledType.MANUAL);
        notificationPanel.setMessage("🧯 Kebakaran tile (" + row + "," + col + ") sudah ditangani.");
        gamePanel.repaint();
    }

    @Override
    public void onPlant(int row, int col) {
        boolean assist = controlPanel.isPlantAssistOn();
        if (assist && gameState.getGold() < PLANT_HELP_COST) {
            notificationPanel.setMessage("🧑‍🌾 Tidak cukup gold untuk bantuan tanam.");
            return;
        }
        if (gridManager.plantTile(row, col)) {
            if (assist) {
                gameState.addGold(-PLANT_HELP_COST);
                notificationPanel.setMessage("🌱 Tanam (bantu petani) tile (" + row + "," + col + "), -"
                        + PLANT_HELP_COST + " gold.");
            } else {
                notificationPanel.setMessage("🌱 Tanam sawit pada tile (" + row + "," + col + ").");
            }
            gamePanel.repaint();
            infoPanel.update(gameState);
        }
    }

    @Override
    public void onHarvest(int row, int col) {
        Tile tile = gridManager.getTile(row, col);
        if (tile != null && tile.isReadyToHarvest()) {
            if (tile.harvest()) {
                gameState.addInventory(1);
                infoPanel.update(gameState);
                notificationPanel.setMessage("🌾 Panen tile (" + row + "," + col + ").");
                gamePanel.repaint();
            }
        }
    }
}
