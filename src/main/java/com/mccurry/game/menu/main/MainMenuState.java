package com.mccurry.game.menu.main;

import com.jme3.app.SimpleApplication;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.file.FileLoader;
import com.mccurry.game.menu.main.event.MainMenuOpened;
import com.mccurry.game.menu.main.event.OpenMenuRequestEvent;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.game.shared.ui.MenuType;
import com.mccurry.game.sound.event.PlayGlobalSoundRequestEvent;
import com.mccurry.game.sound.model.global.GlobalSoundEntry;
import com.mccurry.game.util.ui.UiLocaleUtil;

import com.mccurry.game.util.ui.UiStylingUtil;
import com.mccurry.pixelui.experimental.PixelUiFileLoader;
import com.mccurry.pixelui.experimental.core.UiElement;
import com.mccurry.pixelui.experimental.model.InteractionType;
import com.mccurry.pixelui.experimental.model.command.ExecuteCommand;
import com.mccurry.pixelui.experimental.styling.PixelTexture;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

import static com.mccurry.game.menu.main.LocaleConstants.*;
import static com.mccurry.game.shared.ui.util.TextureUtil.toGrayscale;

@RequiredArgsConstructor
public class MainMenuState extends MenuState {
    private UiElement menuCanvas;
    private final EventBus orchestrationBus;

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        try {
            menuCanvas = PixelUiFileLoader.loadAndCloseStream(FileLoader.loadResource("ui/main_menu.pui.json"), true);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load main menu file.");
        }
        menuCanvas.attachTo(stateGuiNode);
        application.getViewPort().setBackgroundColor(ColorRGBA.Black);

        var newGame = menuCanvas.getChildById("NEW_GAME");
        newGame.addCommand(InteractionType.MOUSE_CLICK, new ExecuteCommand((source) -> {
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.GAMEMODE_SELECTOR)
                            .build(),
                    null
            );
            playClickSound();
        }));
        UiStylingUtil.setTextHoverColor(newGame, ColorRGBA.Red.clone());

        var loadGameButton = menuCanvas.getChildById("LOAD_GAME");
        loadGameButton.setTexture(PixelTexture.of(toGrayscale(loadGameButton.getTexture().getTexture())));

        var settingsButton = menuCanvas.getChildById("SETTINGS");
        settingsButton.addCommand(InteractionType.MOUSE_CLICK, new ExecuteCommand((source) -> {
            orchestrationBus.publish(
                    OpenMenuRequestEvent.builder()
                            .menuType(MenuType.SETTINGS)
                            .build(),
                    null);
            playClickSound();
        }));
        UiStylingUtil.setTextHoverColor(settingsButton, ColorRGBA.Red.clone());


        var bestiaryButton = menuCanvas.getChildById("BESTIARY");
        bestiaryButton.setTexture(PixelTexture.of(toGrayscale(bestiaryButton.getTexture().getTexture())));

        var quitButton = menuCanvas.getChildById("QUIT");
        quitButton.addCommand(InteractionType.MOUSE_CLICK, new ExecuteCommand((source) -> application.stop()));
        UiStylingUtil.setTextHoverColor(quitButton, ColorRGBA.Red.clone());

        getStateManager().getState(GameStateOrchestrator.class).getGameOrchestrationBus().publish(
                new MainMenuOpened(),
                null
        );

        refreshLocale();
    }

    public void refreshLocale() {
        var newGame = menuCanvas.getChildById("NEW_GAME");
        UiLocaleUtil.setTextFor(newGame, LOCALE_KEY_NEW_GAME);

        var loadGameButton = menuCanvas.getChildById("LOAD_GAME");
        UiLocaleUtil.setTextFor(loadGameButton, LOCALE_KEY_LOAD_GAME);

        var settingsButton = menuCanvas.getChildById("SETTINGS");
        UiLocaleUtil.setTextFor(settingsButton, LOCALE_KEY_SETTINGS);

        var bestiaryButton = menuCanvas.getChildById("BESTIARY");
        UiLocaleUtil.setTextFor(bestiaryButton, LOCALE_KEY_BESTIARY);

        var quitButton = menuCanvas.getChildById("QUIT");
        UiLocaleUtil.setTextFor(quitButton, LOCALE_KEY_QUIT);
    }

    private void playClickSound() {
        orchestrationBus.publish(new PlayGlobalSoundRequestEvent(GlobalSoundEntry.MENU_BUTTON_CLICK), null);
    }
}
