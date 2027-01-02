package com.lastdefenders.game.service.validator;

import com.lastdefenders.game.model.Player;
import com.lastdefenders.game.model.actor.support.SupportActorCooldown;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;

public class SupportActorValidator {

    private final SupportConfig config;
    private final SupportActorCooldown cooldown;
    private final SupportActorCooldown globalCooldown;
    private final Player player;

    public SupportActorValidator(SupportConfig config, SupportActorCooldown cooldown,
        SupportActorCooldown globalCooldown, Player player){

        this.config = config;
        this.cooldown = cooldown;
        this.globalCooldown = globalCooldown;
        this.player = player;
    }

    public boolean activate() {
        if (canCreateSupportActor() != ValidationResponseEnum.OK) {
            return false;
        }
        player.spendCommandPoints(config.cost);
        cooldown.begin();
        globalCooldown.begin();
        return true;
    }

    public ValidationResponseEnum canCreateSupportActor(){
        if (player.getWaveCount() < config.unlockWave) {
            return ValidationResponseEnum.LOCKED;
        } else if (globalCooldown.isOnCooldown()) {
            return ValidationResponseEnum.GLOBAL_LOCKOUT;
        } else if (cooldown.isOnCooldown()){
            return ValidationResponseEnum.ON_COOLDOWN;
        } else if (!player.hasEnoughCommandPoints(config.cost)){
            return ValidationResponseEnum.INSUFFICIENT_COMMAND_POINTS;
        } else {
            return ValidationResponseEnum.OK;
        }
    }

    public int getCost() {
        return config.cost;
    }

    public int getUnlockWave() {
        return config.unlockWave;
    }

    public float getGlobalCooldownRemaining() {
        return globalCooldown.getRemaining();
    }
}
