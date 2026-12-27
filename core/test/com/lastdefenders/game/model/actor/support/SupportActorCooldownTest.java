package com.lastdefenders.game.model.actor.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SupportActorCooldownTest {

    @Test
    public void cooldownOnlyAdvancesWhileRunning() {
        SupportActorCooldown cooldown = new SupportActorCooldown(4f);
        cooldown.begin();
        cooldown.setRunning(false);

        cooldown.act(2f);
        assertEquals(4f, cooldown.getRemaining());
        assertTrue(cooldown.isOnCooldown());

        cooldown.setRunning(true);
        cooldown.act(4f);
        assertFalse(cooldown.isOnCooldown());
    }
}
