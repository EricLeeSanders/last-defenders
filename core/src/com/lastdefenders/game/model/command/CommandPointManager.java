package com.lastdefenders.game.model.command;

public class CommandPointManager {

    private final CommandPointConfig config;
    private int points;
    private int waveStartLives;
    private int lastBaseIncome;
    private int lastPressureIncome;
    private int lastLifePressureIncome;
    private int lastTowerPressureIncome;
    private int lastEmergencyIncome;
    private int lastDiscardedIncome;
    private int towersLostThisWave;
    private int lastTowersLost;

    public CommandPointManager(CommandPointConfig config, int startingLives) {
        if (config == null) {
            throw new IllegalArgumentException("Command point config is required");
        }
        this.config = config;
        this.points = Math.min(config.startingPoints, config.maximumPoints);
        this.waveStartLives = startingLives;
    }

    public void startWave(int currentLives) {
        lastEmergencyIncome = 0;
        if (currentLives <= config.emergencyLivesThreshold && points < config.emergencyRefillFloor) {
            lastEmergencyIncome = addPoints(config.emergencyRefillFloor - points);
        }
        waveStartLives = currentLives;
        towersLostThisWave = 0;
    }

    public void recordTowerDestroyed() {
        towersLostThisWave++;
    }

    public void completeWave(int currentLives) {
        int livesLost = Math.max(0, waveStartLives - currentLives);
        lastTowersLost = towersLostThisWave;
        lastBaseIncome = config.baseIncomePerWave;
        lastLifePressureIncome = livesLost * config.pressurePointsPerLifeLost;
        lastTowerPressureIncome = towersLostThisWave * config.pressurePointsPerTowerLost;
        lastPressureIncome = Math.min(config.maximumPressureIncomePerWave,
            lastLifePressureIncome + lastTowerPressureIncome);
        int requestedIncome = lastBaseIncome + lastPressureIncome;
        int awardedIncome = addPoints(requestedIncome);
        lastDiscardedIncome = requestedIncome - awardedIncome;
    }

    public void spend(int cost) {
        if (!hasEnough(cost)) {
            throw new IllegalStateException("Insufficient command points");
        }
        points -= cost;
    }

    private int addPoints(int amount) {
        int previous = points;
        points = Math.min(config.maximumPoints, points + Math.max(0, amount));
        return points - previous;
    }

    public boolean hasEnough(int cost) {
        return points >= cost;
    }

    public int getPoints() {
        return points;
    }

    public int getMaximumPoints() {
        return config.maximumPoints;
    }

    public int getLastBaseIncome() {
        return lastBaseIncome;
    }

    public int getLastPressureIncome() {
        return lastPressureIncome;
    }

    public int getLastLifePressureIncome() {
        return Math.min(lastLifePressureIncome, lastPressureIncome);
    }

    public int getLastTowerPressureIncome() {
        return Math.min(lastTowerPressureIncome,
            Math.max(0, lastPressureIncome - getLastLifePressureIncome()));
    }

    public int getLastTowersLost() {
        return lastTowersLost;
    }

    public int getLastEmergencyIncome() {
        return lastEmergencyIncome;
    }

    public int getLastDiscardedIncome() {
        return lastDiscardedIncome;
    }
}
