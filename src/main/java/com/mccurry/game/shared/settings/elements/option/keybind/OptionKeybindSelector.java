package com.mccurry.game.shared.settings.elements.option.keybind;

import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.mccurry.game.keyBinding.model.KeyBind;
import com.mccurry.game.keyBinding.model.PlayerAction;
import com.mccurry.game.shared.settings.elements.UserSettingsPopulated;
import com.mccurry.game.shared.settings.elements.option.OptionSelector;
import com.mccurry.game.shared.settings.model.UserSettings;
import com.mccurry.pixelui.element.HTextAlignment;
import com.mccurry.pixelui.element.PixelButton;
import com.mccurry.pixelui.element.PixelFont;
import com.mccurry.pixelui.element.PixelTexture;
import com.mccurry.pixelui.element.VTextAlignment;
import lombok.Getter;

public class OptionKeybindSelector extends OptionSelector implements UserSettingsPopulated {
    private final PixelButton bindButton;

    private UserSettings temporaryUserSettings;

    @Getter
    private final PlayerAction managedPlayerAction;

    public OptionKeybindSelector(
            String optionName,
            PlayerAction playerAction,
            Node guiNode,
            InputManager inputManager,
            AssetManager assetManager) {
        super(optionName, assetManager);
        var font = PixelFont.of(assetManager, "Interface/Fonts/settings/settings7px.fnt");
        var background = PixelTexture.of(assetManager, "Interface/GUI/Settings/SettingSelectorBackground.png");
//        bindButton = new Button(keyBindingService.getKeyBindForAction(playerAction).getKeyName());
        bindButton = new PixelButton("");
        bindButton.setTextColor(ColorRGBA.White);
        bindButton.setHoverColor(ColorRGBA.Red);
        bindButton.setFocusColor(ColorRGBA.Red);
        bindButton.setFont(font);
        bindButton.setTexture(background);
        bindButton.setTextVAlignment(VTextAlignment.CENTER);
        bindButton.setTextHAlignment(HTextAlignment.CENTER);


        bindButton.addOnClick(
                source -> {
                    KeyRebindInputListener.getInstance().registerToManager(this,temporaryUserSettings, inputManager, guiNode);
                    source.setText("Press_a_key...");
                }
        );
        managedPlayerAction = playerAction;

        selectorContainer.addChild(bindButton);
    }

    public void setDisplayedBind(KeyBind bind) {
        var keyName = bind.getKeyDisplayName();
        bindButton.setText(keyName);
    }

    @Override
    public void populateWithSettings(UserSettings temporaryUserSettings) {
        this.temporaryUserSettings = temporaryUserSettings;
        setDisplayedBind(temporaryUserSettings.getKeyBinds().get(managedPlayerAction));
    }
}
