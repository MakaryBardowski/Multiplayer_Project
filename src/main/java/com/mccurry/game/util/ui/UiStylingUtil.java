package com.mccurry.game.util.ui;

import com.jme3.math.ColorRGBA;
import com.mccurry.pixelui.experimental.component.TextComponent;
import com.mccurry.pixelui.experimental.core.UiElement;
import com.mccurry.pixelui.experimental.model.command.SetTextColorCommand;

import java.util.function.Supplier;

import static com.mccurry.pixelui.experimental.model.InteractionType.MOUSE_ENTER;
import static com.mccurry.pixelui.experimental.model.InteractionType.MOUSE_EXIT;

public class UiStylingUtil {
    private static void setTextHoverColorSupplier(UiElement element, Supplier<ColorRGBA> supplier){
        var textComponent = element.getComponent(TextComponent.class);
        if(textComponent == null){
            return;
        }

        var dc = textComponent.getTextColor();

        var highlightColor = new SetTextColorCommand(supplier);
        var defaultColor = new SetTextColorCommand(()-> dc);

        element.addCommand(MOUSE_ENTER, highlightColor);
        element.addCommand(MOUSE_EXIT, defaultColor);
    }

    public static void setTextHoverColor(UiElement element, ColorRGBA color){
            setTextHoverColorSupplier(element, () -> color);
    }
}
