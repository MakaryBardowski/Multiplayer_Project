package pocs;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapText;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.post.SceneProcessor;
import com.jme3.profile.AppProfiler;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;

import com.jme3.input.controls.AnalogListener;

import com.jme3.texture.FrameBuffer;

import java.util.ArrayList;
import java.util.List;

import com.jme3.renderer.Camera;
import com.jme3.util.BufferUtils;

import org.lwjgl.opengl.GL11;

import java.nio.IntBuffer;

import com.jme3.math.Vector3f;

public class Main extends SimpleApplication implements AnalogListener {

    private ScrollablePopup popup;

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }

    @Override
    public void simpleInitApp() {
        setDisplayStatView(false);
        setDisplayFps(false);
        flyCam.setEnabled(false);

        popup = new ScrollablePopup(360, 220, 6);
        popup.setPosition(100, 100);

        popup.createContentViewport(
                renderManager,
                guiViewPort.getCamera(),
                viewPort
        );

        for (int i = 0; i < 20; i++) {
            popup.addItem("Inventory item " + (i + 1));
        }

        guiNode.attachChild(popup.getNode());

        inputManager.addMapping(
                "PopupScrollUp",
                new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false)
        );

        inputManager.addMapping(
                "PopupScrollDown",
                new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true)
        );

        inputManager.addListener(
                this,
                "PopupScrollUp",
                "PopupScrollDown"
        );
    }

    @Override
    public void onAnalog(String name, float value, float tpf) {
        if (popup == null) {
            return;
        }

        if (name.equals("PopupScrollUp")) {
            popup.scroll(-value * 3f);
        } else if (name.equals("PopupScrollDown")) {
            popup.scroll(value * 3f);
        }
    }

    public class ScrollablePopup {

        private final Node root = new Node("ScrollablePopup");
        private final Node contentNode = new Node("PopupContent");

        private final float width;
        private final float height;

        private final float padding = 10f;
        private final float rowHeight = 28f;
        private final float scrollbarWidth = 8f;
        private final float headerHeight = 30f;

        private final float viewportWidth;
        private final float viewportHeight;
        private final float scrollbarX;

        private final Material backgroundMaterial;
        private final Material trackMaterial;
        private final Material thumbMaterial;

        private final Material[] rowMaterials = new Material[2];

        private final Geometry scrollbarThumb;

        private final List<Row> rows = new ArrayList<>();

        private ViewPort contentView;

        private float positionX;
        private float positionY;

        private float scrollOffset;

        private class Row {

            Geometry background;
            BitmapText label;

            Row(Geometry background, BitmapText label) {
                this.background = background;
                this.label = label;
            }
        }

        public ScrollablePopup(float width, float height, int visibleRows) {
            this.width = width;
            this.height = height;

            viewportHeight = visibleRows * rowHeight;

            viewportWidth = width
                    - padding * 2
                    - scrollbarWidth
                    - 8f;

            scrollbarX = width - padding - scrollbarWidth;

            backgroundMaterial = material(
                    new ColorRGBA(0.10f, 0.11f, 0.14f, 1f)
            );

            trackMaterial = material(
                    new ColorRGBA(0.06f, 0.07f, 0.09f, 1f)
            );

            thumbMaterial = material(
                    new ColorRGBA(0.40f, 0.44f, 0.52f, 1f)
            );

            rowMaterials[0] = material(
                    new ColorRGBA(0.15f, 0.17f, 0.21f, 1f)
            );

            rowMaterials[1] = material(
                    new ColorRGBA(0.18f, 0.20f, 0.24f, 1f)
            );

            buildBackground();
            buildHeader();
            buildScrollbar();

            scrollbarThumb = new Geometry(
                    "ScrollbarThumb",
                    new Quad(scrollbarWidth, viewportHeight)
            );

            scrollbarThumb.setMaterial(thumbMaterial);
            root.attachChild(scrollbarThumb);

            updateScrollbar();
        }

        /**
         * Creates a separate viewport for popup contents.
         *
         * The content node is attached to rootNode so that JME updates
         * its geometric state normally.
         *
         * This standalone demo moves rootNode out of the main viewport
         * and renders it through the content viewport.
         */
        public void createContentViewport(
                RenderManager renderManager,
                Camera guiCamera,
                ViewPort mainViewPort
        ) {
            // Keep the content attached to the main scene graph
            // so JME updates its transforms and bounds.
            rootNode.attachChild(contentNode);

            updateContentPosition();

            // This is a GUI node, not a 3D scene.
            // Avoid frustum culling; the OpenGL scissor rectangle
            // will handle clipping.
            contentNode.setCullHint(Spatial.CullHint.Never);
            contentNode.setQueueBucket(RenderQueue.Bucket.Gui);

            // Reuse the actual GUI camera.
            // No custom projection or camera orientation is necessary.
            contentView = renderManager.createPostView(
                    "PopupContentView",
                    guiCamera
            );

            // Preserve the color buffer, clear depth.
            contentView.setClearFlags(false, true, false);

            // Prevent the main viewport from rendering the content
            // without clipping.
            mainViewPort.detachScene(rootNode);

            // Register ONLY the content node, not the entire rootNode.
            contentView.attachScene(contentNode);

            contentView.addProcessor(
                    new ScissorClipProcessor(this)
            );
        }

        private void configureContentCamera(
                Camera camera,
                int screenWidth,
                int screenHeight
        ) {
            camera.setParallelProjection(true);

            camera.setFrustum(
                    0.1f,
                    200f,
                    0f,
                    screenWidth,
                    screenHeight,
                    0f
            );

            camera.setLocation(
                    new Vector3f(0f, 0f, 100f)
            );

            camera.lookAt(
                    new Vector3f(0f, 0f, 0f),
                    Vector3f.UNIT_Y
            );
        }

        public Node getNode() {
            return root;
        }

        public void setPosition(float x, float y) {
            positionX = x;
            positionY = y;

            root.setLocalTranslation(x, y, 0);

            updateContentPosition();
        }

        private void updateContentPosition() {
            contentNode.setLocalTranslation(
                    positionX,
                    positionY,
                    0
            );
        }

        public void addItem(String text) {
            int index = rows.size();

            Geometry background = new Geometry(
                    "RowBackground_" + index,
                    new Quad(viewportWidth, rowHeight)
            );

            background.setMaterial(rowMaterials[index % 2]);
            background.setQueueBucket(RenderQueue.Bucket.Gui);

            BitmapText label = new BitmapText(guiFont);
            label.setText(text);
            label.setSize(16f);
            label.setColor(ColorRGBA.White);

            label.setQueueBucket(RenderQueue.Bucket.Gui);

            rows.add(new Row(background, label));

            contentNode.attachChild(background);
            contentNode.attachChild(label);

            updateContent();
        }
        public void removeItem(int index) {
            if (index < 0 || index >= rows.size()) {
                return;
            }

            Row row = rows.remove(index);

            contentNode.detachChild(row.background);
            contentNode.detachChild(row.label);

            updateContent();
        }

        public void clearItems() {
            for (Row row : rows) {
                contentNode.detachChild(row.background);
                contentNode.detachChild(row.label);
            }

            rows.clear();
            scrollOffset = 0;

            updateContent();
        }

        public void scroll(float amount) {
            scrollOffset = Math.max(
                    0f,
                    Math.min(
                            scrollOffset + amount,
                            getMaxScrollOffset()
                    )
            );

            updateContent();
        }

        public float getScrollOffset() {
            return scrollOffset;
        }

        private float getMaxScrollOffset() {
            return Math.max(
                    0f,
                    rows.size() * rowHeight - viewportHeight
            );
        }

        private void buildBackground() {
            Geometry background = new Geometry(
                    "PopupBackground",
                    new Quad(width, height)
            );

            background.setMaterial(backgroundMaterial);
            root.attachChild(background);
        }

        private void buildHeader() {
            Geometry header = new Geometry(
                    "HeaderBackground",
                    new Quad(width, headerHeight)
            );

            header.setMaterial(material(
                    new ColorRGBA(0.17f, 0.19f, 0.24f, 1f)
            ));

            header.setLocalTranslation(
                    0,
                    height - headerHeight,
                    0.3f
            );

            root.attachChild(header);

            BitmapText title = new BitmapText(guiFont);
            title.setText("Scrollable Popup");
            title.setSize(18f);
            title.setColor(ColorRGBA.White);

            title.setLocalTranslation(
                    padding,
                    height - 20,
                    0.4f
            );

            root.attachChild(title);
        }

        private void buildScrollbar() {
            Geometry track = new Geometry(
                    "ScrollbarTrack",
                    new Quad(scrollbarWidth, viewportHeight)
            );

            track.setMaterial(trackMaterial);

            track.setLocalTranslation(
                    scrollbarX,
                    padding,
                    0.2f
            );

            root.attachChild(track);
        }

        private void updateContent() {
            float contentTop = padding + viewportHeight;

            for (int i = 0; i < rows.size(); i++) {
                Row row = rows.get(i);

                float rowY = contentTop
                        - (i + 1) * rowHeight
                        + scrollOffset;

                row.background.setLocalTranslation(
                        padding,
                        rowY,
                        0.15f
                );

                row.label.setLocalTranslation(
                        padding + 10f,
                        rowY + rowHeight / 2f - 5f,
                        0.2f
                );
            }

            updateScrollbar();
        }

        private void updateScrollbar() {
            float thumbHeight;

            if (rows.isEmpty()) {
                thumbHeight = viewportHeight;
            } else {
                thumbHeight = Math.max(
                        20f,
                        viewportHeight * viewportHeight
                                / (rows.size() * rowHeight)
                );
            }

            thumbHeight = Math.min(thumbHeight, viewportHeight);

            float maxScroll = getMaxScrollOffset();

            float progress = maxScroll == 0f
                    ? 0f
                    : scrollOffset / maxScroll;

            float thumbY = padding
                    + viewportHeight
                    - thumbHeight
                    - progress * (viewportHeight - thumbHeight);

            scrollbarThumb.setMesh(
                    new Quad(scrollbarWidth, thumbHeight)
            );

            scrollbarThumb.setLocalTranslation(
                    scrollbarX,
                    thumbY,
                    0.25f
            );
        }

        private Material material(ColorRGBA color) {
            Material mat = new Material(
                    assetManager,
                    "Common/MatDefs/Misc/Unshaded.j3md"
            );

            mat.setColor("Color", color);

            return mat;
        }

        public float getClipX() {
            return positionX + padding;
        }

        public float getClipY() {
            return positionY + padding;
        }

        public float getClipWidth() {
            return viewportWidth;
        }

        public float getClipHeight() {
            return viewportHeight;
        }
    }

    private static class ScissorClipProcessor implements SceneProcessor {

        private final ScrollablePopup popup;

        private boolean initialized;

        private boolean previousScissorEnabled;

        private final IntBuffer previousScissorBox =
                BufferUtils.createIntBuffer(4);

        ScissorClipProcessor(ScrollablePopup popup) {
            this.popup = popup;
        }

        @Override
        public void initialize(RenderManager rm, ViewPort vp) {
            initialized = true;
        }

        @Override
        public boolean isInitialized() {
            return initialized;
        }

        @Override
        public void preFrame(float tpf) {
            /*
             * Save the state before RenderManager configures this
             * viewport's framebuffer and camera.
             */
            previousScissorEnabled =
                    GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

            previousScissorBox.clear();

            GL11.glGetIntegerv(
                    GL11.GL_SCISSOR_BOX,
                    previousScissorBox
            );
        }

        private void applyScissor() {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);

            int x = Math.round(popup.getClipX());
            int y = Math.round(popup.getClipY());

            int width = Math.round(popup.getClipWidth());
            int height = Math.round(popup.getClipHeight());

            // OpenGL uses bottom-left coordinates.
            GL11.glScissor(
                    x,
                    y,
                    width,
                    height
            );
        }

        @Override
        public void postQueue(RenderQueue rq) {
            /*
             * RenderManager configures the camera/viewport after
             * preFrame(), which also sets its viewport clip rectangle.
             *
             * Apply our smaller rectangle here, immediately before
             * the opaque queue is rendered.
             */
            applyScissor();
        }

        @Override
        public void postFrame(FrameBuffer out) {
            // Restore the previous scissor rectangle.
            GL11.glScissor(
                    previousScissorBox.get(0),
                    previousScissorBox.get(1),
                    previousScissorBox.get(2),
                    previousScissorBox.get(3)
            );

            if (previousScissorEnabled) {
                GL11.glEnable(GL11.GL_SCISSOR_TEST);
            } else {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            }
        }

        @Override
        public void reshape(ViewPort vp, int w, int h) {
            // The GUI camera is managed by SimpleApplication.
        }

        @Override
        public void cleanup() {
            initialized = false;
        }

        @Override
        public void setProfiler(AppProfiler profiler) {
        }
    }
}