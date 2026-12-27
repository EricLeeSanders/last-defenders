package com.lastdefenders.game.service.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.lastdefenders.game.model.Player;
import com.lastdefenders.game.model.actor.support.SupportActorCooldown;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SupportActorValidatorTest {

    private Player player;
    private SupportActorCooldown cooldown;
    private SupportActorCooldown globalCooldown;
    private SupportConfig config;

    @BeforeEach
    public void setUp() {
        player = mock(Player.class);
        cooldown = mock(SupportActorCooldown.class);
        globalCooldown = mock(SupportActorCooldown.class);
        config = new SupportConfig();
        config.cost = 55;
        config.unlockWave = 12;
        doReturn(12).when(player).getWaveCount();
        doReturn(true).when(player).hasEnoughCommandPoints(55);
    }

    private SupportActorValidator createValidator() {
        return new SupportActorValidator(config, cooldown, globalCooldown, player);
    }

    @Test
    public void lockedBeforeUnlockWave() {
        doReturn(11).when(player).getWaveCount();
        assertEquals(ValidationResponseEnum.LOCKED, createValidator().canCreateSupportActor());
    }

    @Test
    public void globalLockoutPrecedesIndividualCooldown() {
        doReturn(true).when(globalCooldown).isOnCooldown();
        doReturn(true).when(cooldown).isOnCooldown();
        assertEquals(ValidationResponseEnum.GLOBAL_LOCKOUT, createValidator().canCreateSupportActor());
    }

    @Test
    public void onCooldown() {
        doReturn(true).when(cooldown).isOnCooldown();
        assertEquals(ValidationResponseEnum.ON_COOLDOWN, createValidator().canCreateSupportActor());
    }

    @Test
    public void insufficientCommandPoints() {
        doReturn(false).when(player).hasEnoughCommandPoints(55);
        assertEquals(ValidationResponseEnum.INSUFFICIENT_COMMAND_POINTS,
            createValidator().canCreateSupportActor());
    }

    @Test
    public void activateSpendsPointsAndStartsBothCooldowns() {
        SupportActorValidator validator = createValidator();
        validator.activate();
        verify(player).spendCommandPoints(55);
        verify(cooldown).begin();
        verify(globalCooldown).begin();
    }
}
