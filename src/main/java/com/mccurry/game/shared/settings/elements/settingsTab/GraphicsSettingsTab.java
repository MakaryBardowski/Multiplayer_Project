package com.mccurry.game.shared.settings.elements.settingsTab;

import com.jme3.asset.AssetManager;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.shared.settings.elements.option.OptionDropdownSelector;
import com.mccurry.game.shared.settings.model.ResolutionSettings;
import com.mccurry.game.shared.settings.model.UserSettings;
import com.mccurry.pixelui.element.PixelContainer;

import java.util.ArrayList;
import java.util.Arrays;

import static com.mccurry.game.shared.settings.elements.settingsTab.SettingsTabLocaleKeys.GRAPHICS_RESOLUTION;


public class GraphicsSettingsTab extends SettingsTab {

    private UserSettings temporaryUserSettings;

    private final OptionDropdownSelector<ResolutionSettings> resolutionOption;
    private PixelContainer paddingContainer;

    public GraphicsSettingsTab(
            AssetManager assetManager
    ) {
        super(assetManager);

        var resolutionOptions = new ArrayList<>(Arrays.stream(ResolutionSettings.values()).toList());
        resolutionOption = new OptionDropdownSelector<>(
                LocalizedString.get(GRAPHICS_RESOLUTION),
                        resolutionOptions
                ,
                ro -> ro.name().replace("R_", ""),
                6,
                source -> {
                    var selectedItem = (ResolutionSettings) source.getSelectedItem();
                    temporaryUserSettings.setResolutionSetting(selectedItem);
                },
                assetManager
        );

        this.addChild(resolutionOption);

        paddingContainer = new PixelContainer();

        this.addChild(paddingContainer);

        layout();
    }

    private void layout() {
        this.setSize(360, 135-18);

        var insets = getTabInsets();
        this.setInsets(insets);

        paddingContainer.setSize(
                this.getWidth(), this.getHeight() - (resolutionOption.getHeight() +insets.getTop() + insets.getBottom())
        );
    }

    @Override
    public void populateWithSettings(UserSettings temporaryUserSettings) {
        this.temporaryUserSettings = temporaryUserSettings;
        resolutionOption.setSelectedItem(this.temporaryUserSettings.getResolutionSetting());
    }
}
