package com.mccurry.game.shared.settings.elements.option;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.mccurry.pixelui.element.Axis;
import com.mccurry.pixelui.element.BoxLayout;
import com.mccurry.pixelui.element.FillMode;
import com.mccurry.pixelui.element.HTextAlignment;
import com.mccurry.pixelui.element.Insets3f;
import com.mccurry.pixelui.element.PixelContainer;
import com.mccurry.pixelui.element.PixelFont;
import com.mccurry.pixelui.element.PixelLabel;
import com.mccurry.pixelui.element.VTextAlignment;

public abstract class OptionSelector extends PixelContainer {
    private static final int OPTION_CONTAINER_INSETS_TOP_BOTTOM = 1;
    private static final int OPTION_CONTAINER_SIZE_X = 180;
    private static final int OPTION_CONTAINER_INSETS_LEFT = 60;
    protected final int MAX_SELECTOR_SIZE_X = OPTION_CONTAINER_SIZE_X-OPTION_CONTAINER_INSETS_LEFT;

    protected final PixelLabel label;
    protected final PixelContainer selectorContainer;

    public OptionSelector(String optionName, AssetManager assetManager){
        this.setLayout(new BoxLayout(FillMode.EVEN, Axis.X));

        label = new PixelLabel(optionName);
        label.setTextColor(ColorRGBA.White);

        var resolutionLabelFont = PixelFont.of(assetManager,"Interface/Fonts/settings/settings7px.fnt");
        label.setFont(resolutionLabelFont);

        label.setTextVAlignment(VTextAlignment.CENTER);
        label.setTextHAlignment(HTextAlignment.LEFT);

        selectorContainer = new PixelContainer();
        selectorContainer.setInsets(new Insets3f(0,0,OPTION_CONTAINER_INSETS_LEFT,0));

        this.addChild(label);
        this.addChild(selectorContainer);
        layout();
    }

    private void layout() {
        label.setSize(OPTION_CONTAINER_SIZE_X, 12);
        selectorContainer.setSize(OPTION_CONTAINER_SIZE_X, 12);
        this.setSize(OPTION_CONTAINER_SIZE_X*2,12+(OPTION_CONTAINER_INSETS_TOP_BOTTOM*2));
        this.setInsets(new Insets3f(OPTION_CONTAINER_INSETS_TOP_BOTTOM, OPTION_CONTAINER_INSETS_TOP_BOTTOM,0,0));
    }
}
