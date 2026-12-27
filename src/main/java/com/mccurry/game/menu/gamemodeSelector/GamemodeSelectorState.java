package com.mccurry.game.menu.gamemodeSelector;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.file.FileLoader;
import com.mccurry.game.menu.main.event.OpenMenuRequestEvent;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.game.shared.ui.MenuType;
import com.mccurry.game.sound.event.PlayGlobalSoundRequestEvent;
import com.mccurry.game.sound.model.global.GlobalSoundEntry;
import com.mccurry.game.util.ui.UiLocaleUtil;
import com.mccurry.pixelui.experimental.PixelUiFileLoader;
import com.mccurry.pixelui.experimental.core.UiElement;
import com.mccurry.pixelui.experimental.model.InteractionType;

import java.io.IOException;

import static com.mccurry.game.menu.gamemodeSelector.LocaleConstants.*;

public class GamemodeSelectorState extends MenuState {
    private UiElement menuCanvas;
    private AssetManager assetManager;

    private EventBus orchestrationBus;

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        orchestrationBus = application.getStateManager().getState(GameStateOrchestrator.class).getGameOrchestrationBus();
        assetManager = application.getAssetManager();

        try {
            menuCanvas = PixelUiFileLoader.loadAndCloseStream(FileLoader.loadResource("ui/gamemode_selector.pui.json"), true);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load main menu file.");
        }
        menuCanvas.attachTo(stateGuiNode);

        var singlePlayer = menuCanvas.getChildById("SINGLE");
        var hostMultiplayer = menuCanvas.getChildById("HOST_MULTI");
        var joinMultiplayer = menuCanvas.getChildById("JOIN_MULTI");

        singlePlayer.addCommand(InteractionType.MOUSE_CLICK,
                button -> {
                    playClickSound();
                    orchestrationBus.publish(
                            OpenMenuRequestEvent.builder()
                                    .menuType(MenuType.LOBBY_SINGLEPLAYER)
                                    .build(),
                            null
                    );
                });

        joinMultiplayer.addCommand(InteractionType.MOUSE_CLICK, button -> {
            playClickSound();
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.LOBBY_CLIENT)
                            .build(),
                    null
            );
        });

        hostMultiplayer.addCommand(InteractionType.MOUSE_CLICK, button -> {
            playClickSound();
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.LOBBY_HOST)
                            .build(),
                    null
            );
        });

        UiLocaleUtil.setTextFor(singlePlayer, LOCALE_KEY_SINGLEPLAYER);
        UiLocaleUtil.setTextFor(joinMultiplayer, LOCALE_KEY_JOIN_MULTIPLAYER);
        UiLocaleUtil.setTextFor(hostMultiplayer, LOCALE_KEY_HOST_MULTIPLAYER);
    }

    private void playClickSound() {
        orchestrationBus.publish(new PlayGlobalSoundRequestEvent(GlobalSoundEntry.MENU_BUTTON_CLICK), null);
    }
}
