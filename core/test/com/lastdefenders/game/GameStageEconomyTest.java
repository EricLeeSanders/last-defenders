package com.lastdefenders.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class GameStageEconomyTest {

    @Test
    public void calculateWaveOverMoneyUsesBaseRewardForStableRuns() {

        assertEquals(410, GameStage.calculateWaveOverMoney(20, 20, 1000));
    }

    @Test
    public void calculateWaveOverMoneyAddsCatchUpRewardForStrugglingRuns() {

        int stableReward = GameStage.calculateWaveOverMoney(20, 20, 1000);
        int catchUpReward = GameStage.calculateWaveOverMoney(20, 4, 100);

        assertTrue(catchUpReward > stableReward);
    }

    @Test
    public void calculateWaveOverMoneyReducesRewardForRichRuns() {

        int stableReward = GameStage.calculateWaveOverMoney(20, 20, 1000);
        int richReward = GameStage.calculateWaveOverMoney(20, 20, 4000);

        assertTrue(richReward < stableReward);
    }

    @Test
    public void calculateWaveOverMoneyKeepsMinimumReward() {

        assertEquals(100, GameStage.calculateWaveOverMoney(1, 20, 10000));
    }

    @Test
    public void capsCatchUpBonusAndCashPenalty() {
        assertEquals(630, GameStage.calculateWaveOverMoney(20, 1, 0));
        assertEquals(150, GameStage.calculateWaveOverMoney(20, 20, 10000));
    }
}
