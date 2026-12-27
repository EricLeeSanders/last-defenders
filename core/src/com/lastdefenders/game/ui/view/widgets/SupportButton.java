package com.lastdefenders.game.ui.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.lastdefenders.game.model.actor.support.SupportActorCooldown;
import com.lastdefenders.game.model.actor.support.SupportActor;
import com.lastdefenders.game.service.validator.ValidationResponseEnum;
import com.lastdefenders.game.ui.presenter.SupportPresenter;

/**
 * Created by Eric on 11/12/2016.
 */

public class SupportButton extends Group {

    private ImageButton button;
    private SupportActorCooldown cooldown;
    private Label lblCooldown;
    private SupportPresenter presenter;
    private Class<? extends SupportActor> supportType;

    public SupportButton(Skin skin, String name, Class<? extends SupportActor> supportType, int cost,
        float fontScale, SupportActorCooldown cooldown, SupportPresenter presenter) {

        this.setTransform(false);
        this.cooldown = cooldown;
        this.presenter = presenter;
        this.supportType = supportType;


        this.button = new ImageButton(skin, "support");
        button.setSize(133, 100);
        addActor(button);

        Label lblTitle = new Label(name.replaceAll(" ", "\n"), skin);
        lblTitle.setFontScale(0.4f * fontScale);
        lblTitle.setAlignment(Align.center);
        lblTitle.setBounds(5, 57, button.getWidth() - 10, 38);
        addActor(lblTitle);

        Table costRow = new Table();
        costRow.setTransform(false);
        costRow.setBounds(0, 8, button.getWidth(), 20);
        Image supportPointsIcon = new Image(skin.getAtlas().findRegion("support-points"));
        supportPointsIcon.setScaling(Scaling.fit);
        costRow.add(supportPointsIcon).size(18, 20).padRight(3);

        Label lblCost = new Label(String.valueOf(cost), skin);
        lblCost.setFontScale(0.4f * fontScale);
        lblCost.setAlignment(Align.center);
        costRow.add(lblCost);
        addActor(costRow);

        LabelStyle lblCooldownStyle = new LabelStyle(skin.get(LabelStyle.class));
        lblCooldownStyle.fontColor = Color.RED;
        lblCooldown = new Label("", lblCooldownStyle);
        lblCooldown.setFontScale(0.32f * fontScale);
        lblCooldown.setAlignment(Align.center);
        lblCooldown.setBounds(0, 31, button.getWidth(), 22);
        lblCooldown.setVisible(false);
        addActor(lblCooldown);

    }

    public void update(){
        ValidationResponseEnum response = presenter.getSupportAvailability(supportType);
        button.setDisabled(response != ValidationResponseEnum.OK);
        lblCooldown.setVisible(response != ValidationResponseEnum.OK);
        switch (response) {
            case ON_COOLDOWN:
                lblCooldown.setText((int) Math.ceil(cooldown.getRemaining()));
                break;
            case LOCKED:
                lblCooldown.setText("Wave " + presenter.getSupportUnlockWave(supportType));
                break;
            case INSUFFICIENT_COMMAND_POINTS:
                lblCooldown.setText("Need points");
                break;
            case GLOBAL_LOCKOUT:
                lblCooldown.setText((int) Math.ceil(presenter.getGlobalLockoutRemaining(supportType)));
                break;
            default:
                lblCooldown.setText("");
                break;
        }

    }

    @Override
    public void act(float delta) {

        super.act(delta);
        update();
    }
}
