package com.mccurry.game.menu.settings;

import com.jme3.app.SimpleApplication;
import com.jme3.scene.Node;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.shared.settings.elements.UserSettingsPanel;
import com.mccurry.game.shared.settings.model.ResolutionSettings;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.pixelui.element.Vector3i;

public class UserSettingsMenuState extends MenuState {
    private UserSettingsPanel userSettingsPanel;

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        var stateManager = application.getStateManager();
        var bus = stateManager.getState(GameStateOrchestrator.class).getGameOrchestrationBus();
        userSettingsPanel = new UserSettingsPanel(bus,stateManager,application.getAssetManager());
        userSettingsPanel.attachToNode(stateGuiNode);
        layout();
    }


    public void layout() {
        var baseResolution = ResolutionSettings.R_640x360;

        userSettingsPanel.setLocalTranslation(new Vector3i(
                (baseResolution.getWidth()-userSettingsPanel.getWidth())/2,
                (baseResolution.getHeight()+userSettingsPanel.getHeight())/2,
                2
        ));
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        var stateManager = getApplication().getStateManager();
        userSettingsPanel.populateWithSettings(stateManager.getState(GameStateOrchestrator.class).getUserSettingsDeepClone());
    }

}
