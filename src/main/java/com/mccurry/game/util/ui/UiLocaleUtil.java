package com.mccurry.game.util.ui;

import com.mccurry.game.locale.LocalizedString;
import com.mccurry.pixelui.experimental.component.TextComponent;
import com.mccurry.pixelui.experimental.core.UiElement;

import static com.mccurry.game.shared.ui.MenuState.METADATA_LOCALE_KEY;

public class UiLocaleUtil {
    public static void setTextFor(UiElement element, String localeKey){
        element.getDelegate().setUserData(METADATA_LOCALE_KEY, localeKey);
        var textComponent = element.getComponent(TextComponent.class);
        if(textComponent == null){
            return;
        }

        textComponent.setText(LocalizedString.get(localeKey));
    }
}
