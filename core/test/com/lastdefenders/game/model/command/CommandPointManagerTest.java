package com.lastdefenders.game.model.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CommandPointManagerTest {

    private CommandPointConfig config;

    @BeforeEach
    public void setUp() {
        config = new CommandPointConfig();
        config.startingPoints = 40;
        config.maximumPoints = 100;
        config.baseIncomePerWave = 15;
        config.maximumPressureIncomePerWave = 15;
        config.pressurePointsPerLifeLost = 3;
        config.pressurePointsPerTowerLost = 4;
        config.emergencyLivesThreshold = 5;
        config.emergencyRefillFloor = 30;
    }

    @Test
    public void towerLossAddsCappedPressureIncome() {
        CommandPointManager manager = new CommandPointManager(config, 20);
        manager.recordTowerDestroyed();
        manager.recordTowerDestroyed();
        manager.completeWave(18);

        assertEquals(69, manager.getPoints());
        assertEquals(6, manager.getLastLifePressureIncome());
        assertEquals(8, manager.getLastTowerPressureIncome());
        assertEquals(2, manager.getLastTowersLost());
        manager.startWave(18);
        assertEquals(2, manager.getLastTowersLost());
    }

    @Test
    public void awardsBaseAndPressureIncome() {
        CommandPointManager manager = new CommandPointManager(config, 20);
        manager.completeWave(17);
        assertEquals(64, manager.getPoints());
        assertEquals(15, manager.getLastBaseIncome());
        assertEquals(9, manager.getLastPressureIncome());
    }

    @Test
    public void capsIncomeAndRecordsDiscardedPoints() {
        CommandPointManager manager = new CommandPointManager(config, 20);
        manager.completeWave(15);
        manager.completeWave(10);
        manager.completeWave(5);
        assertEquals(100, manager.getPoints());
        assertEquals(30, manager.getLastDiscardedIncome());
    }

    @Test
    public void emergencyReserveOnlyRaisesLowMeterToFloor() {
        CommandPointManager manager = new CommandPointManager(config, 20);
        manager.spend(35);
        manager.startWave(5);
        assertEquals(30, manager.getPoints());
        assertEquals(25, manager.getLastEmergencyIncome());
    }

    @Test
    public void spendingCannotOverdrawMeter() {
        CommandPointManager manager = new CommandPointManager(config, 20);
        assertThrows(IllegalStateException.class, () -> manager.spend(41));
        assertEquals(40, manager.getPoints());
    }
}
