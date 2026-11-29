package com.mccurry.game.menu.main;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.texture.Texture;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.menu.main.event.CloseMenuRequestEvent;
import com.mccurry.game.menu.main.event.MainMenuOpened;
import com.mccurry.game.menu.main.event.OpenMenuRequestEvent;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.shared.settings.model.ResolutionSettings;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.game.shared.ui.MenuType;
import com.mccurry.game.sound.event.PlayGlobalSoundRequestEvent;
import com.mccurry.game.sound.model.global.GlobalSoundEntry;
import com.mccurry.pixelui.element.PixelUiCommand;
import com.mccurry.pixelui.element.button.PixelButton;
import com.mccurry.pixelui.model.HTextAlignment;
import com.mccurry.pixelui.model.PixelFont;
import com.mccurry.pixelui.model.PixelTexture;
import com.mccurry.pixelui.model.VTextAlignment;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.mccurry.game.menu.main.LocaleConstants.*;
import static com.mccurry.game.shared.ui.util.TextureUtil.toGrayscale;

@RequiredArgsConstructor
public class MainMenuState extends MenuState {
    private AssetManager assetManager;
    private final List<PixelButton> buttons = new ArrayList<>();

    private final EventBus orchestrationBus;

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        assetManager = application.getAssetManager();
        application.getViewPort().setBackgroundColor(ColorRGBA.Black);


        var newGameButton = newMainMenuButton(LOCALE_KEY_NEW_GAME, button -> {
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.GAMEMODE_SELECTOR)
                            .build(),
                    null
            );
        }, true);

        var loadGameButton = newMainMenuButton(LOCALE_KEY_LOAD_GAME, null, false);

        var settingsButton = newMainMenuButton(LOCALE_KEY_SETTINGS, button -> orchestrationBus.publish(
                OpenMenuRequestEvent.builder()
                        .menuType(MenuType.SETTINGS)
                        .build(),
                null
        ), true);

        var bestiaryButton = newMainMenuButton(LOCALE_KEY_BESTIARY, null, false);

        var quitButton = newMainMenuButton(LOCALE_KEY_QUIT, button -> application.stop(), true);


        buttons.add(newGameButton);
        buttons.add(loadGameButton);
        buttons.add(settingsButton);
        buttons.add(bestiaryButton);
        buttons.add(quitButton);

        buttons.forEach(stateGuiNode::attachChild);

        getStateManager().getState(GameStateOrchestrator.class).getGameOrchestrationBus().publish(
                new MainMenuOpened(),
                null
        );


        layout();
    }

    private void layout() {
        var baseResolution = ResolutionSettings.R_640x360;

        var buttonIndexPlusOne = 1;
        for (var button : buttons) {
            var buttonSizeY = button.getHeight();
            var buttonSizeX = button.getWidth();
            Spatial node = button;
            while (node != null) {
                node = node.getParent();
            }

            var screenHeight = baseResolution.getHeight();
            var topButtonMargin = (int) screenHeight * 0.19f;
            var distanceBetweenButtons = (int) buttonSizeY * 0.3f;

            var buttonX = ((int) (baseResolution.getWidth() * 0.98f)) - buttonSizeX;

            button.setLocalTranslation(new Vector3f(
                    buttonX,
                    screenHeight - topButtonMargin -
                            ((buttonIndexPlusOne - 1) * distanceBetweenButtons) -
                            ((buttonIndexPlusOne - 1) * buttonSizeY),
                    1
            ));

            buttonIndexPlusOne++;
        }
    }

    private PixelButton newMainMenuButton(
            String localeKey,
            @Nullable PixelUiCommand<PixelButton> onClick,
            boolean enabled
    ) {
        var button = new PixelButton(LocalizedString.get(localeKey));
        button.setUserData(METADATA_LOCALE_KEY, localeKey);
        button.setTextVAlignment(VTextAlignment.CENTER);
        button.setTextHAlignment(HTextAlignment.CENTER);
        button.setHoverColor(ColorRGBA.Red.clone());
        button.setFocusColor(ColorRGBA.Red.clone());

        var font = PixelFont.of(assetManager, "Interface/Fonts/pixelFlat11.fnt");
        button.setFont(font);
        button.setTextColor(ColorRGBA.White.clone());

        PixelUiCommand<PixelButton> defaultClickCommand;

        if (onClick != null) {
            defaultClickCommand = source -> {
                playClickSound();
                onClick.execute(source);
            };
        } else {
            defaultClickCommand = source -> {
                playClickSound();
            };
        }

        button.addOnClick(defaultClickCommand);


        var pixelTexture = PixelTexture.of(assetManager, "Interface/GUI/MainMenu/MainMenuButton.png");

        if (!enabled) {
            button.setTextColor(ColorRGBA.DarkGray);
            button.setEnabled(false);
            pixelTexture = PixelTexture.of(toGrayscale(pixelTexture.getTexture()));
        }

        button.setTexture(pixelTexture);


        return button;
    }

    public void refreshLocale() {
        buttons.forEach(button -> {
                    var localeKey = (String) button.getUserData(METADATA_LOCALE_KEY);
                    var localizedText = LocalizedString.get(localeKey);
                    button.setText(localizedText);
                }
        );
    }

    private void playClickSound() {
        orchestrationBus.publish(new PlayGlobalSoundRequestEvent(GlobalSoundEntry.MENU_BUTTON_CLICK), null);
    }
}
