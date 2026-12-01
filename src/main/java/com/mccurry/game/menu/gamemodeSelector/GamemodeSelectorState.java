package com.mccurry.game.menu.gamemodeSelector;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.menu.main.event.OpenMenuRequestEvent;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.shared.settings.model.ResolutionSettings;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.game.shared.ui.MenuType;
import com.mccurry.game.sound.event.PlayGlobalSoundRequestEvent;
import com.mccurry.game.sound.model.global.GlobalSoundEntry;
import com.mccurry.pixelui.element.HTextAlignment;
import com.mccurry.pixelui.element.PixelButton;
import com.mccurry.pixelui.element.PixelFont;
import com.mccurry.pixelui.element.PixelTexture;
import com.mccurry.pixelui.element.PixelUiCommand;
import com.mccurry.pixelui.element.VTextAlignment;
import com.mccurry.pixelui.element.Vector3i;
import org.jetbrains.annotations.Nullable;

import static com.mccurry.game.menu.gamemodeSelector.LocaleConstants.*;
import static com.mccurry.game.shared.ui.util.TextureUtil.toGrayscale;

public class GamemodeSelectorState extends MenuState {
    private AssetManager assetManager;

    private EventBus orchestrationBus;

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        orchestrationBus = application.getStateManager().getState(GameStateOrchestrator.class).getGameOrchestrationBus();
        assetManager = application.getAssetManager();

        var singlePlayer = newGamemodeButton(LOCALE_KEY_SINGLEPLAYER, null, true);
        var hostMultiplayer = newGamemodeButton(LOCALE_KEY_HOST_MULTIPLAYER, null, true);
        var joinMultiplayer = newGamemodeButton(LOCALE_KEY_JOIN_MULTIPLAYER, null, true);

        var baseResolution = ResolutionSettings.R_640x360;

        var buttonX = ((int)(baseResolution.getWidth() * 0.98f)) - singlePlayer.getWidth();


        singlePlayer.setLocalTranslation(new Vector3i(buttonX, 240,1));

        singlePlayer.addOnClick(
                button -> {
                    orchestrationBus.publish(
                            OpenMenuRequestEvent.builder()
                                    .menuType(MenuType.LOBBY_SINGLEPLAYER)
                                    .build(),
                            null
                    );
                }
        );

        joinMultiplayer.setLocalTranslation(new Vector3i(buttonX, 190,1));
        joinMultiplayer.addOnClick(button -> {
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.LOBBY_CLIENT)
                            .build(),
                    null
            );
        });

        hostMultiplayer.setLocalTranslation(new Vector3i(buttonX, 140,1));
        hostMultiplayer.addOnClick(button -> {
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.LOBBY_HOST)
                            .build(),
                    null
            );
        });


        singlePlayer.attachToNode(stateGuiNode);
        hostMultiplayer.attachToNode(stateGuiNode);
        joinMultiplayer.attachToNode(stateGuiNode);
    }


    private PixelButton newGamemodeButton(
            String localeKey,
            @Nullable PixelUiCommand<PixelButton> onClick,
            boolean enabled
    ) {
        var button = new PixelButton(LocalizedString.get(localeKey));
        button.setUserData(METADATA_LOCALE_KEY,localeKey);
        button.setTextVAlignment(VTextAlignment.CENTER);
        button.setTextHAlignment(HTextAlignment.CENTER);
        button.setHoverColor(ColorRGBA.Red.clone());
        button.setFocusColor(ColorRGBA.Red.clone());

        var font = PixelFont.of(assetManager,"Interface/Fonts/pixelFlat11.fnt");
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

    private void playClickSound(){
        orchestrationBus.publish(new PlayGlobalSoundRequestEvent(GlobalSoundEntry.MENU_BUTTON_CLICK),null);
    }
}
