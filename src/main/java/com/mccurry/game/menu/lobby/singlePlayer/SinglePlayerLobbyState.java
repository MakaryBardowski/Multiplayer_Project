package com.mccurry.game.menu.lobby.singlePlayer;

import com.jme3.anim.*;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.control.AbstractControl;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Quad;
import com.mccurry.events.core.EventBus;
import com.mccurry.game.constants.CameraConstants;
import com.mccurry.game.locale.LocalizedString;
import com.mccurry.game.menu.lobby.PlayerClassRegistry;
import com.mccurry.game.menu.lobby.singlePlayer.launcher.SinglePlayerGameLaunchParams;
import com.mccurry.game.menu.lobby.singlePlayer.launcher.SinglePlayerGameLauncher;
import com.mccurry.game.menu.lobby.model.SelectablePlayerClass;
import com.mccurry.game.orchestrator.GameStateOrchestrator;
import com.mccurry.game.shared.settings.model.ResolutionSettings;
import com.mccurry.game.shared.ui.MenuState;
import com.mccurry.game.sound.event.PlayGlobalSoundRequestEvent;
import com.mccurry.game.sound.model.global.GlobalSoundEntry;
import com.mccurry.pixelui.element.Axis;
import com.mccurry.pixelui.element.BoxLayout;
import com.mccurry.pixelui.element.FillMode;
import com.mccurry.pixelui.element.HTextAlignment;
import com.mccurry.pixelui.element.Insets3f;
import com.mccurry.pixelui.element.PixelButton;
import com.mccurry.pixelui.element.PixelContainer;
import com.mccurry.pixelui.element.PixelFont;
import com.mccurry.pixelui.element.PixelLabel;
import com.mccurry.pixelui.element.PixelTexture;

import com.mccurry.pixelui.element.PixelUiCommand;
import com.mccurry.pixelui.element.SpringGridLayout;
import com.mccurry.pixelui.element.VTextAlignment;
import com.mccurry.pixelui.element.Vector3i;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static com.mccurry.game.menu.lobby.singlePlayer.LocaleConstants.LOCALE_KEY_START_GAME;
import static com.mccurry.game.shared.ui.util.TextureUtil.toGrayscale;

public class SinglePlayerLobbyState extends MenuState {
    private AssetManager assetManager;

    private EventBus orchestrationBus;
    private Map<SelectablePlayerClass, PixelButton> buttonsByClass = new HashMap<>();
    private PixelLabel classNameLabel;
    private PixelLabel classDescriptionLabel;
    private SelectablePlayerClass currentPickedClass;

    private final SinglePlayerGameLauncher launcher = new SinglePlayerGameLauncher();


    private PixelButton confirmButton;

    @Override
    public void createSceneOnce(SimpleApplication application, Node stateSceneNode) {
        // Create 20x20 quad
        var quad = new Quad(6f, 6f);
        var floor = new Geometry("Floor", quad);

        // Move so center is at (0,0,0)
        floor.setLocalTranslation(-3f, 0f, 3f);
        floor.rotate(-((float) Math.PI / 2f), 0f, 0f); // make it horizontal

        // Unlit material
        var mat = new Material(
                application.getAssetManager(),
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        mat.setColor("Color", ColorRGBA.Blue); // chosen color
        floor.setMaterial(mat);

        stateSceneNode.attachChild(floor);


        var armatureRootNode = (Node) application.getAssetManager().loadModel("Models/HumanArmature/HumanArmature.j3o");
        setupModelLight(armatureRootNode);
        stateSceneNode.attachChild(armatureRootNode);

        AmbientLight al = new AmbientLight();
        al.setColor(ColorRGBA.White.mult(0.5f));
        armatureRootNode.addLight(al);

        var skinningControl = armatureRootNode.getChild("Armature").getControl(SkinningControl.class);
        var composer = armatureRootNode.getChild("Armature").getControl(AnimComposer.class);

        var armature = skinningControl.getArmature();

        var legsMask = new ArmatureMask();
        legsMask.addBones(armature, "Pelvis", "ThighR", "ThighL", "ShinR", "ShinL", "FootR", "FootL");

        var upperBodyMask = new ArmatureMask();
        upperBodyMask.addBones(armature,
                "Head",
                "Spine", "ArmL", "ArmR", "ForearmR", "ForearmL", "HandR", "HandL");

        composer.makeLayer("LowerBody", legsMask);
        composer.makeLayer("UpperBody", upperBodyMask);

        composer.setCurrentAction("Lower_Stand", "LowerBody");


//        composer.setCurrentAction("Upper_HoldRifle", "UpperBody");
        composer.setCurrentAction("Upper_AimRifle", "UpperBody");


        armatureRootNode.getChild("Armature").addControl(new AbstractControl() {
                                                             private float pitch = 0;

                                                             boolean up = true;
                                                             boolean down = false;

                                                             @Override
                                                             protected void controlUpdate(float deltaTime) {
                                                                 var maxDownPitch = 80 * FastMath.DEG_TO_RAD;
                                                                 var maxUpPitch = 70 * FastMath.DEG_TO_RAD;
                                                                 if (up) {
                                                                     pitch += 90 * deltaTime * FastMath.DEG_TO_RAD;
                                                                     if (pitch >= maxUpPitch) {
                                                                         down = true;
                                                                         up = false;
                                                                         pitch = maxUpPitch;
                                                                     }
                                                                 }
                                                                 if (down) {
                                                                     pitch += -90 * deltaTime * FastMath.DEG_TO_RAD;
                                                                     if (pitch <= -maxDownPitch) {
                                                                         down = false;
                                                                         up = true;
                                                                         pitch = -maxDownPitch;
                                                                     }
                                                                 }

                                                                 armatureRootNode.rotate(0, 0.2f * deltaTime, 0);
                                                             }

                                                             @Override
                                                             protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
                                                                 // todo: rece musza obracac sie TYLKO gdy celujesz (zadna inna animacja)

                                                                 var head = armature.getJoint("Head");
                                                                 var torso = armature.getJoint("Spine");
                                                                 var upperArmR = armature.getJoint("ArmR");
                                                                 var upperArmL = armature.getJoint("ArmL");


                                                                 var torsoPitchFraction = 0.3f;
                                                                 var headPitchFraction = 1f / 3f;
                                                                 var handsPitchFraction = 1 - torsoPitchFraction - 0.1f; // because hands are attached to torso, the sum is = pitch instead of rotating both by pitch


                                                                 if (pitch > 0 * FastMath.DEG_TO_RAD) {
                                                                     torsoPitchFraction = 0.4f;
                                                                     headPitchFraction = 0.3f;
                                                                     handsPitchFraction = 1 - torsoPitchFraction - 0.2f;
                                                                 }


                                                                 // rotate around heads local X axis
                                                                 var headXAxis = head.getLocalRotation().mult(Vector3f.UNIT_X);
                                                                 var handsPitchQuat = new Quaternion().fromAngleAxis(pitch * handsPitchFraction, headXAxis);
                                                                 upperArmR.setLocalRotation(handsPitchQuat.mult(upperArmR.getLocalRotation()));
                                                                 upperArmL.setLocalRotation(handsPitchQuat.mult(upperArmL.getLocalRotation()));

                                                                 var headPitchQuat = new Quaternion().fromAngleAxis(pitch * headPitchFraction, headXAxis);
                                                                 head.setLocalRotation(headPitchQuat.mult(head.getLocalRotation()));


                                                                 var torsoXAxis = torso.getLocalRotation().mult(Vector3f.UNIT_X);
                                                                 var torsoPitch = new Quaternion().fromAngleAxis(pitch * torsoPitchFraction, torsoXAxis);
                                                                 torso.setLocalRotation(torsoPitch.mult(torso.getLocalRotation()));


                                                                 // torso is parent of both upper arms and head so updates them too
                                                                 torso.update();
                                                             }
                                                         }
        );


        // wazne! skinning control musi byc PO controlu ktory ustawia rotacje kosci
        var armatureSpatial = armatureRootNode.getChild("Armature");
        armatureSpatial.removeControl(skinningControl);
        armatureSpatial.addControl(skinningControl);
        // wazne! skinning control musi byc PO controlu ktory ustawia rotacje kosci

//        Node shinR = skin.getAttachmentsNode("ShinR");
//        Node shinL = skin.getAttachmentsNode("ShinL");
//        Node thighR = skin.getAttachmentsNode("ThighR");
//        Node thighL = skin.getAttachmentsNode("ThighL");
//        Node spine = skin.getAttachmentsNode("Spine");
//        Node head = skin.getAttachmentsNode("Head");
//        Node forearmR = skin.getAttachmentsNode("ForearmR");
//        Node forearmL = skin.getAttachmentsNode("ForearmL");


//        shinR.attachChild(createUnshadedBoxNode());
//        shinL.attachChild(createUnshadedBoxNode());
//        thighR.attachChild(createUnshadedBoxNode());
//        thighL.attachChild(createUnshadedBoxNode());
//        spine.attachChild(createUnshadedBoxNode());
    }

    public Node createUnshadedBoxNode() {
        Box box2 = new Box(0.02f, 0.02f, 0.02f);
        Geometry red = new Geometry("Box", box2);
        Material mat2 = new Material(getApplication().getAssetManager(),
                "Common/MatDefs/Misc/Unshaded.j3md");
        mat2.setColor("Color", ColorRGBA.Red);
        red.setMaterial(mat2);
        Node n = new Node();
        n.attachChild(red);
        return n;
    }

    public void setupModelLight(Node node) {
        for (Spatial c : node.getChildren()) {

            if (c != null) {
                if (c instanceof Geometry g) {
                    Material originalMaterial = g.getMaterial();

                    if (originalMaterial.getTextureParam("BaseColorMap") != null) {
                        Material newMaterial = new Material(getApplication().getAssetManager(), "Common/MatDefs/Light/Lighting.j3md");
                        newMaterial.setTexture("DiffuseMap", originalMaterial.getTextureParam("BaseColorMap").getTextureValue());
                        g.setMaterial(newMaterial);
                    }
                } else if (c instanceof Node n) {
                    setupModelLight(n);
                }
            }
        }
    }

    @Override
    public void createUiOnce(SimpleApplication application, Node stateGuiNode) {
        orchestrationBus = application.getStateManager().getState(GameStateOrchestrator.class).getGameOrchestrationBus();
        assetManager = application.getAssetManager();
        var classPanel = classPanel(assetManager);

        var classPanelX = 10;
        classPanel.setLocalTranslation(new Vector3i(classPanelX, 330, 1));


        confirmButton = confirmButton(LOCALE_KEY_START_GAME, button -> {
            playClickSound();
            button.setEnabled(false);
            button.setText("Loading...");

            launcher.launch(
                    getStateManager(),
                    SinglePlayerGameLaunchParams.builder()
                            .playerClass(currentPickedClass)
                            .build()
            );
        }, true);

        var baseResolution = ResolutionSettings.R_640x360;
        var buttonX = ((int) (baseResolution.getWidth() * 0.98f)) - confirmButton.getWidth();
        confirmButton.setLocalTranslation(new Vector3i(buttonX, 60, 1));

        classPanel.attachToNode(stateGuiNode);
        confirmButton.attachToNode(stateGuiNode);
    }

    private PixelContainer classPanel(AssetManager assetManager) {
        var container = new PixelContainer();
        container.setSize(137, 71+180);

        var classSelectionContainer = new PixelContainer();
        classSelectionContainer.setTexture(PixelTexture.of(assetManager, "Interface/GUI/Lobby/ClassPanel.png"));

        var classGrid = new PixelContainer();
        classGrid.setLayout(new SpringGridLayout(Axis.X, Axis.Y, FillMode.NONE, FillMode.NONE));
        classGrid.setInsets(new Insets3f(4, 2, 3, 3));
        classGrid.setSize(131, 65);

        classSelectionContainer.addChild(classGrid);

        int col = 0;
        int row = 0;


        PixelButton initialClassButton = null;

        for (var clazz : PlayerClassRegistry.getSelectablePlayerClasses()) {

            var classButton = classIconOf(clazz, assetManager);

            if (initialClassButton == null) {
                initialClassButton = classButton;
            }

            var wrapper = new PixelContainer();

            // 1px gap only between cells
            int top = (row > 0) ? 1 : 0;
            int left = (col > 0) ? 1 : 0;

            wrapper.setInsets(new Insets3f(top, 0, left, 0));
            wrapper.setSize(classButton.getWidth() + left, classButton.getHeight() + top);

            wrapper.addChild(classButton);
            classGrid.addChild(wrapper, col, row);

            col++;
            if (col > 3) {
                col = 0;
                row++;
            }
        }

        var classDetailsPanel = new PixelContainer();
        classDetailsPanel.setLayout(new BoxLayout(FillMode.NONE, Axis.Y));
        classDetailsPanel.setTexture(PixelTexture.of(assetManager, "Interface/GUI/Lobby/ClassDetailsPanel.png"));

        classNameLabel = new PixelLabel(null);
        classNameLabel.setTexture(PixelTexture.of(assetManager, "Interface/GUI/Settings/SettingsTabButton.png"));
        classNameLabel.setInsets(new Insets3f(0, 0, 23, 24));
        classNameLabel.setTextVAlignment(VTextAlignment.CENTER);
        classNameLabel.setTextHAlignment(HTextAlignment.CENTER);

        var font = PixelFont.of(assetManager, "Interface/Fonts/settings/settings7px.fnt");
        classNameLabel.setFont(font);
        classNameLabel.setTextColor(ColorRGBA.White.clone());

        classDescriptionLabel = new PixelLabel(null);
        classDescriptionLabel.setInsets(new Insets3f(3, 3, 3, 3));
        classDescriptionLabel.setSize(131, 180 - 18 - 6);
        classDescriptionLabel.setFont(font);
        classDescriptionLabel.setTextColor(ColorRGBA.White.clone());

        classDetailsPanel.addChild(classNameLabel);
        classDetailsPanel.addChild(classDescriptionLabel);

        container.addChild(classSelectionContainer);
        container.addChild(classDetailsPanel);

        initialClassButton.click();

        return container;
    }

    private PixelButton confirmButton(
            String localeKey,
            @Nullable PixelUiCommand<PixelButton> onClick,
            boolean enabled
    ) {
        var button = new PixelButton(LocalizedString.get(localeKey));
        button.setUserData(METADATA_LOCALE_KEY, localeKey);
        button.setTextVAlignment(VTextAlignment.CENTER);
        button.setTextHAlignment(HTextAlignment.CENTER);
        button.setHoverColor(ColorRGBA.Red.clone());
        button.setFocusColor(ColorRGBA.Red.clone());

        var font = PixelFont.of(assetManager, "Interface/Fonts/pixelFlat11.fnt");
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


    public PixelButton classIconOf(SelectablePlayerClass playerClass, AssetManager assetManager) {
        var b = new PixelButton("");
        buttonsByClass.put(playerClass, b);


        b.setTexture(PixelTexture.of(assetManager, playerClass.getIconPath()));
        b.addOnClick(
                clickedButton -> {
                    clickedButton.setTexture(PixelTexture.of(assetManager, playerClass.getSelecedIconPath()));

                    currentPickedClass = playerClass;

                    classNameLabel.setText(playerClass.getName());
                    classDescriptionLabel.setText(playerClass.getDescription());

                    buttonsByClass.entrySet().forEach(entry -> {
                        var button1 = entry.getValue();
                        var buttonClass = entry.getKey();

                        if (button1 != clickedButton) {
                            button1.setTexture(PixelTexture.of(assetManager, buttonClass.getIconPath()));
                        }
                    });

                }
        );

        return b;
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        confirmButton.setEnabled(true);
        confirmButton.setText(LocalizedString.get(LOCALE_KEY_START_GAME));
        getApplication().getViewPort().setBackgroundColor(ColorRGBA.DarkGray);
        getApplication().getCamera().setLocation(new Vector3f(1, 2, -5)); // 0,1,-5
        getApplication().getCamera().lookAt(new Vector3f(0, 1, 10), Vector3f.UNIT_Y);
    }

    @Override
    protected void onDisable() {
        super.onDisable();
        CameraConstants.applyDefaultTransform(getApplication().getCamera());
        getApplication().getViewPort().setBackgroundColor(ColorRGBA.Black);
    }

    private void playClickSound() {
        orchestrationBus.publish(new PlayGlobalSoundRequestEvent(GlobalSoundEntry.MENU_BUTTON_CLICK), null);
    }
}
