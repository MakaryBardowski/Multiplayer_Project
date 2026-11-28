package com.mccurry.game.shared.settings.elements.option;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;
import com.mccurry.game.Main;
import com.mccurry.pixelui.element.GuiScaleSupplier;
import com.mccurry.pixelui.element.dropdown.DropdownItemData;
import com.mccurry.pixelui.element.dropdown.PixelDropdown;
import com.mccurry.pixelui.model.PixelFont;
import com.mccurry.pixelui.model.PixelTexture;
import com.simsilica.lemur.Command;
import com.simsilica.lemur.ListBox;
import com.simsilica.lemur.core.VersionedList;

import java.util.List;


public class OptionDropdownSelector<T> extends OptionSelector {
    private final PixelDropdown<T> selector;

    public OptionDropdownSelector(
            String optionName,
            List<T> list,
            com.google.common.base.Function<T, String> stringTransform,
            int maxVisibleItems,
            Command<ListBox> onDropdownClick,
            AssetManager assetManager) {
        super(optionName, assetManager);

        selector = new PixelDropdown<>(
                new DropdownItemData<>(VersionedList.wrap(list),stringTransform),
                PixelFont.of(assetManager, "Interface/Fonts/settings/settings7px.fnt"),
                PixelTexture.of(assetManager, "Interface/GUI/Settings/SettingSelectorBackground.png"),
                new GuiScaleSupplier(Main::getGuiScale)
        );
        selector.setMaximumVisibleItems(maxVisibleItems);

        selector.getListBox().addClickCommands(onDropdownClick);

        selectorContainer.addChild(selector);
        layout();
    }

    private void layout() {
        selector.setPreferredSize(
                new Vector3f(
                        MAX_SELECTOR_SIZE_X,
                        12,
                        1
                )
        );
        float width = selector.getPreferredSize().x;
        Vector3f popupSize = selector.getPopupContainer().getPreferredSize().clone();
        popupSize.setX(width);
        selector.getPopupContainer().setPreferredSize(popupSize);
    }

    public void setSelectedItem(T dropdownItem){
        selector.setSelectedItem(dropdownItem);
    }
}
