package com.lastdefenders.game.model.command;

public class CommandPointConfig {

    public int startingPoints;
    public int maximumPoints;
    public int baseIncomePerWave;
    public int maximumPressureIncomePerWave;
    public int pressurePointsPerLifeLost;
    public int pressurePointsPerTowerLost;
    public int emergencyLivesThreshold;
    public int emergencyRefillFloor;
    public float globalLockoutSeconds;
    public SupportConfig landMine;
    public SupportConfig supplyDrop;
    public SupportConfig airStrike;
    public SupportConfig apache;

    public static class SupportConfig {
        public int cost;
        public float cooldownSeconds;
        public int unlockWave;
        public float range;
        public float attack;
        public float durationSeconds;
        public float controlDurationSeconds;
        public float movementScale;
        public boolean stripArmor;
        public float damageReduction;
        public float damageReductionDurationSeconds;
        public boolean prioritizeTanks;
    }
}
