package com.lastdefenders.game.service.actorplacement;

import com.lastdefenders.game.model.actor.support.SupportActor;
import com.lastdefenders.game.service.factory.SupportActorFactory;
import com.lastdefenders.game.service.validator.SupportActorValidator;
import com.lastdefenders.game.service.validator.ValidationResponseEnum;
import com.lastdefenders.util.Logger;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import java.util.Map;

public class SupportActorPlacement {
    private SupportActorFactory factory;
    private Map<Class<? extends SupportActor>, SupportActorValidator> validatorsMap;
    private SupportActor currentSupportActor;
    private boolean placementComplete;

    public SupportActorPlacement(SupportActorFactory factory,
            Map<Class<? extends SupportActor>, SupportActorValidator> validatorsMap){
        this.factory = factory;
        this.validatorsMap = validatorsMap;
    }

    /**
     * Determines if support actors can be created
     */
    public ValidationResponseEnum canCreateSupport(Class<? extends SupportActor> type) {
        SupportActorValidator validator = validatorsMap.get(type);
        return validator.canCreateSupportActor();

    }

    public <T extends SupportActor> void createSupportActor(Class<T> type) {

        Logger.info("SupportActorPlacement: Creating supply actor: " + type.getSimpleName());
        ValidationResponseEnum validationResponse = canCreateSupport(type);
        if (validationResponse == ValidationResponseEnum.OK) {
            currentSupportActor = factory.loadSupportActor(type, true);
            currentSupportActor.initialize();
            placementComplete = false;
        } else {
            throw new IllegalStateException("Can't create " + type.getSimpleName() + ". Validation Response: " + validationResponse);
        }

    }

    public boolean setPlacement(LDVector2 clickCoords) {

        if (supportActorValidState()) {
            placementComplete = currentSupportActor.setPlacement(clickCoords);
            return placementComplete;
        }
        return false;
    }


    public void finish() {
        if (!isCurrentSupportActor() || !placementComplete) {
            return;
        }
        SupportActorValidator validator = validatorsMap.get(currentSupportActor.getClass());
        if (!validator.activate()) {
            removeCurrentSupportActor();
            return;
        }
        currentSupportActor.ready();
        currentSupportActor = null;
    }

    public boolean supportActorValidState(){

        return isCurrentSupportActor();
    }

    public void removeCurrentSupportActor() {

        Logger.info("SupportActorPlacement: removing Support Actor");
        if (isCurrentSupportActor()) {
            currentSupportActor.freeActor();
            currentSupportActor = null;
        }
    }

    public boolean isCurrentSupportActor() {

        return (currentSupportActor != null);
    }

    public SupportActor getCurrentSupportActor() {

        return currentSupportActor;
    }

    public int getCommandPointCost(Class<? extends SupportActor> type) {
        return validatorsMap.get(type).getCost();
    }

    public int getUnlockWave(Class<? extends SupportActor> type) {
        return validatorsMap.get(type).getUnlockWave();
    }

    public float getGlobalCooldownRemaining(Class<? extends SupportActor> type) {
        return validatorsMap.get(type).getGlobalCooldownRemaining();
    }
}
