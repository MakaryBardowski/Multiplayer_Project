package com.mccurry.game.shared.settings.elements.settingsTab;

import com.jme3.asset.AssetManager;
import com.mccurry.game.shared.settings.elements.UserSettingsPopulated;
import com.mccurry.pixelui.element.Insets3f;
import com.mccurry.pixelui.element.PixelContainer;


public abstract class SettingsTab extends PixelContainer implements UserSettingsPopulated {
    protected final AssetManager assetManager;

    public SettingsTab(AssetManager assetManager){
        this.assetManager = assetManager;
    }

    protected Insets3f getTabInsets() {
        return new Insets3f(
                2,
                2,
                7,
                7
        );
    }
}
