package com.mccurry.game.shared.settings.elements;

import com.jme3.app.state.AppStateManager;
import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.Main;
import com.mccurry.game.menu.main.event.CloseMenuRequestEvent;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.shared.settings.elements.settingsTab.ControlsSettingsTab;
import com.mccurry.game.shared.settings.elements.settingsTab.GraphicsSettingsTab;
import com.mccurry.game.shared.settings.elements.settingsTab.SettingsTab;
import com.mccurry.game.shared.settings.elements.settingsTab.SoundSettingsTab;
import com.mccurry.game.shared.settings.event.MainThreadSettingsAppliedEvent;
import com.mccurry.game.shared.settings.model.UserSettings;
import com.mccurry.game.shared.ui.MenuType;
import com.mccurry.pixelui.element.PixelUiCommand;
import com.mccurry.pixelui.element.button.PixelButton;
import com.mccurry.pixelui.element.container.Axis;
import com.mccurry.pixelui.element.container.BoxLayout;
import com.mccurry.pixelui.element.container.FillMode;
import com.mccurry.pixelui.element.container.PixelContainer;
import com.mccurry.pixelui.element.label.PixelLabel;
import com.mccurry.pixelui.model.HTextAlignment;
import com.mccurry.pixelui.model.PixelFont;
import com.mccurry.pixelui.model.PixelTexture;
import com.mccurry.pixelui.model.VTextAlignment;

import java.util.ArrayList;
import java.util.List;

import static com.mccurry.game.shared.settings.elements.SettingsPanelLocaleKeys.*;
import static com.mccurry.game.shared.ui.util.TextureUtil.toGrayscale;

public class UserSettingsPanel extends PixelContainer implements UserSettingsPopulated {

    private SettingsTab currentSelectedOptionsTab;

    private final PixelLabel settingsLabel;

    private final PixelContainer headerContainer;
    private final PixelContainer settingsButtonsContainer;

    private final List<PixelButton> optionTabButtons;

    private UserSettings temporaryUserSettings; // options that will be commited when "apply" is clicked
    private final GraphicsSettingsTab graphicsSettingsTab;
    private final ControlsSettingsTab controlsSettingsTab;
    private final SoundSettingsTab soundSettingsTab;

    private final PixelButton cancelBtn;
    private final PixelButton applyBtn;
    private final PixelContainer spaceBetweenActionButtons = new PixelContainer();

    public UserSettingsPanel(
            EventBus orchestrationBus,
            AppStateManager appStateManager,
            AssetManager assetManager
    ) {
        this.setLayout(new BoxLayout(FillMode.NONE, Axis.Y));
        var panelTexture = PixelTexture.of(assetManager, "Interface/GUI/Settings/SettingsPanel.png");
        this.setTexture(panelTexture);

        var headerFont = PixelFont.of(assetManager, "Interface/Fonts/pixel20.fnt");
        var textColor = ColorRGBA.White.clone();

        headerContainer = new PixelContainer();

        settingsLabel = new PixelLabel(LocalizedString.get(SETTINGS_LABEL));
        settingsLabel.setTextHAlignment(HTextAlignment.CENTER);
        settingsLabel.setTextVAlignment(VTextAlignment.CENTER);

        headerContainer.addChild(settingsLabel);

        settingsLabel.setFont(headerFont);
        settingsLabel.setFontSize(settingsLabel.getFontSize() * 0.7f); // todo: remove float scaling

        settingsLabel.setTextColor(textColor);


        var settingTabContainer = new PixelContainer();
        settingTabContainer.setSize(360, 135 - 18);

        graphicsSettingsTab = new GraphicsSettingsTab(
                assetManager
        );
        soundSettingsTab = new SoundSettingsTab(
                assetManager
        );

        controlsSettingsTab = new ControlsSettingsTab(
                ((Main) appStateManager.getApplication()).getGuiNode(),
                appStateManager.getApplication().getInputManager(),
                assetManager
        );

        settingsButtonsContainer = new PixelContainer();

        settingsButtonsContainer.setLayout(new BoxLayout(FillMode.NONE, Axis.X));


        var graphicsBtn = settingsTabButton(SETTINGS_GRAPHICS, assetManager, true, textColor);
        graphicsBtn.addOnClick(new PixelUiCommand<PixelButton>() {
                                   @Override
                                   public void execute(PixelButton source) {
                                       if (currentSelectedOptionsTab != null && currentSelectedOptionsTab != graphicsSettingsTab) {
                                           currentSelectedOptionsTab.removeFromParent();
                                       }
                                       currentSelectedOptionsTab = graphicsSettingsTab;
                                       settingTabContainer.addChild(currentSelectedOptionsTab);
                                       source.setTextColor(ColorRGBA.Red);
                                       optionTabButtons.stream().filter(btn -> btn != source).forEach(btn -> btn.setTextColor(ColorRGBA.White));
                                   }

                               }
        );

        var soundBtn = settingsTabButton(SETTINGS_SOUND, assetManager, true, textColor);
        soundBtn.addOnClick(new PixelUiCommand<PixelButton>() {
            @Override
            public void execute(PixelButton source) {
                if (currentSelectedOptionsTab != null && currentSelectedOptionsTab != soundSettingsTab) {
                    currentSelectedOptionsTab.removeFromParent();
                }
                currentSelectedOptionsTab = soundSettingsTab;
                settingTabContainer.addChild(currentSelectedOptionsTab);
                source.setTextColor(ColorRGBA.Red);
                optionTabButtons.stream().filter(btn -> btn != source).forEach(btn -> btn.setTextColor(ColorRGBA.White));
            }
        });

        var gameplayBtn = settingsTabButton(SETTINGS_GAMEPLAY, assetManager, false, textColor);

        var controlsBtn = settingsTabButton(SETTINGS_CONTROLS, assetManager, true, textColor);
        controlsBtn.addOnClick(new PixelUiCommand<PixelButton>() {
            @Override
            public void execute(PixelButton source) {
                if (currentSelectedOptionsTab != null && currentSelectedOptionsTab != controlsSettingsTab) {
                    currentSelectedOptionsTab.removeFromParent();
                }
                currentSelectedOptionsTab = controlsSettingsTab;
                settingTabContainer.addChild(currentSelectedOptionsTab);
                source.setTextColor(ColorRGBA.Red);
                optionTabButtons.stream().filter(btn -> btn != source).forEach(btn -> btn.setTextColor(ColorRGBA.White));
            }
        });

        optionTabButtons = new ArrayList<>();
        optionTabButtons.add(graphicsBtn);
        optionTabButtons.add(soundBtn);
        optionTabButtons.add(gameplayBtn);
        optionTabButtons.add(controlsBtn);

        graphicsBtn.click();

        this.addChild(headerContainer);
        this.addChild(settingsButtonsContainer);

        this.addChild(settingTabContainer);

        var actionButtonsContainer = new PixelContainer();
        actionButtonsContainer.setLayout(new BoxLayout(FillMode.EVEN, Axis.X));

        cancelBtn = settingsTabButton(SETTINGS_CANCEL, assetManager, true, textColor);
        cancelBtn.addOnClick(source -> {
//            close menu event
            orchestrationBus.publish(
                    CloseMenuRequestEvent.builder().menuType(MenuType.SETTINGS).build(),
                    null
            );
        });

        applyBtn = settingsTabButton(SETTINGS_APPLY, assetManager, true, textColor);
        applyBtn.addOnClick(source -> {
            commitNewSettings(orchestrationBus);
            populateWithSettings(temporaryUserSettings.deepClone());
        });

        spaceBetweenActionButtons.setSize(
                360 - 2 * 90, 18
        );

        actionButtonsContainer.addChild(cancelBtn);
        actionButtonsContainer.addChild(spaceBetweenActionButtons);
        actionButtonsContainer.addChild(applyBtn);

        actionButtonsContainer.setSize(spaceBetweenActionButtons.getWidth() + cancelBtn.getWidth() + applyBtn.getWidth(), 18);

        this.addChild(actionButtonsContainer);

        layout();
    }


    private void layout() {
        headerContainer.setSize(360, 27);
        settingsButtonsContainer.setSize(360, 18);
    }


    private PixelButton settingsTabButton(String localeKey, AssetManager assetManager, boolean enabled, ColorRGBA textColor) {

        var button = new PixelButton(LocalizedString.get(localeKey));

        var pixelTexture = PixelTexture.of(assetManager, "Interface/GUI/Settings/SettingsTabButton.png");

        if (!enabled) {
            button.setTextColor(ColorRGBA.DarkGray);
            button.setEnabled(false);
            pixelTexture = PixelTexture.of(toGrayscale(pixelTexture.getTexture()));
        }

        button.setTexture(pixelTexture);


        var buttonFont = PixelFont.of(assetManager, "Interface/Fonts/settings/settings7px.fnt");
        button.setLocalTranslation(0, 0, 1);

        button.setTextHAlignment(HTextAlignment.CENTER);
        button.setTextVAlignment(VTextAlignment.CENTER);

        button.setFont(buttonFont);

        button.setFocusColor(ColorRGBA.Red.clone());
        button.setHoverColor(ColorRGBA.Red.clone());
        button.setTextColor(textColor);
        settingsButtonsContainer.addChild(button);

        return button;
    }


    @Override
    public void populateWithSettings(UserSettings temporaryUserSettings) {
        this.temporaryUserSettings = temporaryUserSettings;
        graphicsSettingsTab.populateWithSettings(this.temporaryUserSettings);
        controlsSettingsTab.populateWithSettings(this.temporaryUserSettings);
        soundSettingsTab.populateWithSettings(this.temporaryUserSettings);
    }

    private void commitNewSettings(EventBus orchestrationBus) {
        orchestrationBus.publish(
                MainThreadSettingsAppliedEvent.builder().newSettings(temporaryUserSettings).build(),
                null
        );
    }
}
