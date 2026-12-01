package com.mccurry.game.shared.settings.elements.settingsTab;


import com.jme3.asset.AssetManager;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.shared.settings.elements.option.slider.SliderOptionSelector;
import com.mccurry.game.shared.settings.model.UserSettings;
import com.mccurry.pixelui.element.PixelContainer;

import static com.mccurry.game.shared.settings.elements.settingsTab.SettingsTabLocaleKeys.*;

public class SoundSettingsTab extends SettingsTab {

    private UserSettings temporaryUserSettings;

    private final SliderOptionSelector masterVolumeOption;
    private final SliderOptionSelector musicVolumeOption;
    private final SliderOptionSelector sfxVolumeOption;
    private final SliderOptionSelector gunshotVolumeOption;

    private final PixelContainer paddingContainer;

    public SoundSettingsTab(
            AssetManager assetManager
    ) {
        super(assetManager);
        var insets = getTabInsets();
        this.setInsets(insets);
        this.setSize(360, 135 - 18);

        masterVolumeOption = new SliderOptionSelector(LocalizedString.get(SOUND_MASTER),
                (s) -> {
                    temporaryUserSettings.getSoundSettings().setMasterVolume((int) Math.round(s.getModel().getValue()));
                }, assetManager);

        musicVolumeOption = new SliderOptionSelector(LocalizedString.get(SOUND_MUSIC),
                (s) -> {
                    temporaryUserSettings.getSoundSettings().setMusicVolume((int) Math.round(s.getModel().getValue()));
                }, assetManager);

        sfxVolumeOption = new SliderOptionSelector(LocalizedString.get(SOUND_SFX),
                (s) -> {
                    temporaryUserSettings.getSoundSettings().setSfxVolume((int) Math.round(s.getModel().getValue()));
                }, assetManager);

        gunshotVolumeOption = new SliderOptionSelector(LocalizedString.get(SOUND_GUNSHOT), (s) -> {
            temporaryUserSettings.getSoundSettings().setGunshotVolume((int) Math.round(s.getModel().getValue()));
        }, assetManager);

        this.addChild(masterVolumeOption);
        this.addChild(musicVolumeOption);
        this.addChild(sfxVolumeOption);
        this.addChild(gunshotVolumeOption);

        paddingContainer = new PixelContainer();

        this.addChild(paddingContainer);

        paddingContainer.setSize(
                this.getWidth(), this.getHeight() - (4*masterVolumeOption.getHeight() +insets.getTop() + insets.getBottom())
        );
    }

    @Override
    public void populateWithSettings(UserSettings temporaryUserSettings) {
        this.temporaryUserSettings = temporaryUserSettings;
        masterVolumeOption.setValue(this.temporaryUserSettings.getSoundSettings().getMasterVolume());
        musicVolumeOption.setValue(this.temporaryUserSettings.getSoundSettings().getMusicVolume());
        sfxVolumeOption.setValue(this.temporaryUserSettings.getSoundSettings().getSfxVolume());
        gunshotVolumeOption.setValue(this.temporaryUserSettings.getSoundSettings().getGunshotVolume());
    }
}