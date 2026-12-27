package com.lastdefenders.game.service.actorplacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.lastdefenders.game.model.Player;
import com.lastdefenders.game.model.actor.support.LandMine;
import com.lastdefenders.game.model.actor.support.SupportActorCooldown;
import com.lastdefenders.game.model.command.CommandPointConfig;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;
import com.lastdefenders.game.service.factory.SupportActorFactory;
import com.lastdefenders.game.service.validator.SupportActorValidator;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SupportPointPlacementTest {

    private Application previousApp;
    private final Player player = new Player();
    private final LandMine mine = mock(LandMine.class);
    private final SupportActorCooldown cooldown = new SupportActorCooldown(18f);
    private final SupportActorCooldown lockout = new SupportActorCooldown(4f);
    private final LDVector2 point = new LDVector2(50, 50);
    private SupportActorPlacement placement;

    @BeforeEach
    public void setUp() {
        previousApp = Gdx.app;
        Gdx.app = mock(Application.class);
        CommandPointConfig config = new CommandPointConfig();
        config.startingPoints = 40;
        config.maximumPoints = 100;
        player.initializeCommandPoints(config);

        SupportConfig landMine = new SupportConfig();
        landMine.unlockWave = 1;
        landMine.cost = 20;
        SupportActorValidator validator = new SupportActorValidator(landMine, cooldown, lockout, player);
        SupportActorFactory factory = mock(SupportActorFactory.class);
        when(factory.loadSupportActor(LandMine.class, true)).thenReturn(mine);
        when(mine.setPlacement(point)).thenReturn(true);
        placement = new SupportActorPlacement(factory, Collections.singletonMap(LandMine.class, validator));
        placement.createSupportActor(LandMine.class);
    }

    @AfterEach
    public void restoreApplication() {
        Gdx.app = previousApp;
    }

    @Test
    public void confirmChargesPointsOnceAndLeavesCashAlone() {
        int cash = player.getMoney();
        placement.setPlacement(point);
        placement.finish();
        placement.finish();

        assertEquals(20, player.getCommandPoints());
        assertEquals(cash, player.getMoney());
        assertTrue(cooldown.isOnCooldown());
        assertTrue(lockout.isOnCooldown());
        verify(mine).ready();
    }

    @Test
    public void cancelFreesPreviewWithoutCharging() {
        placement.setPlacement(point);
        placement.removeCurrentSupportActor();
        placement.finish();

        assertEquals(40, player.getCommandPoints());
        assertFalse(cooldown.isOnCooldown());
        assertFalse(lockout.isOnCooldown());
        verify(mine).freeActor();
        verify(mine, never()).ready();
    }

    @Test
    public void incompletePlacementDoesNotActivate() {
        when(mine.setPlacement(point)).thenReturn(false);
        placement.setPlacement(point);
        placement.finish();

        assertEquals(40, player.getCommandPoints());
        assertFalse(cooldown.isOnCooldown());
        assertFalse(lockout.isOnCooldown());
        verify(mine, never()).ready();
    }

    @Test
    public void rechecksAvailabilityBeforeActivating() {
        placement.setPlacement(point);
        lockout.begin();
        placement.finish();

        assertEquals(40, player.getCommandPoints());
        assertFalse(cooldown.isOnCooldown());
        assertFalse(placement.isCurrentSupportActor());
        verify(mine, never()).ready();
        verify(mine).freeActor();
    }
}
