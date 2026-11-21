package com.goworigins.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.goworigins.animation.FrameSet;
import com.goworigins.resources.ResourceManager;
import com.goworigins.resources.ResourceNode;

import java.util.EnumMap;

/**
 * Dibuja arboles, rocas y minerales con los sprites del juego.
 * Los minerales muestran el frame siguiente a medida que se los explota.
 * Si falta un sprite, dibuja un rectangulo de color.
 */
public class ResourceRenderer {

    private static final String MINERALS = "sprites/Objects/minerales/";
    private static final String TREES = "sprites/Objects/arbol/normal/";

    private final SpriteBatch batch;
    private final Texture pixel;

    // Minerales: frames desde "entero" hasta "agotado"
    private final EnumMap<ResourceNode.ResourceType, FrameSet> mineralFrames =
        new EnumMap<>(ResourceNode.ResourceType.class);

    private final FrameSet treeFull;
    private final FrameSet treeStump;

    public ResourceRenderer() {

        batch = new SpriteBatch();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        loadMineral(ResourceNode.ResourceType.ROCA, "roca/roca", 64);
        loadMineral(ResourceNode.ResourceType.MINERAL, "hierro/hierro", 64);
        loadMineral(ResourceNode.ResourceType.HIERRO, "hierro/hierro", 64);
        loadMineral(ResourceNode.ResourceType.ORO, "oro/oro", 64);
        loadMineral(ResourceNode.ResourceType.AMATISTA, "amatista/amatista", 44);
        loadMineral(ResourceNode.ResourceType.ESMERALDA, "esmeralda/esmeralda", 64);
        loadMineral(ResourceNode.ResourceType.RUBI, "rubi/rubi", 64);
        loadMineral(ResourceNode.ResourceType.ZAFIRO, "zafiro/zafiro", 64);

        // El arbol entero es el primer frame de talar.png (172x200)
        treeFull = FrameSet.sheet(TREES + "talar.png", 172, 200).scale(0.6f);
        treeStump = FrameSet.files(TREES + "arbolTalado.png").scale(1.5f);
    }

    private void loadMineral(ResourceNode.ResourceType type, String path, float height) {
        mineralFrames.put(type, FrameSet.sequence(MINERALS + path).toHeight(height));
    }

    public void render(ResourceManager resourceManager, OrthographicCamera camera) {

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (ResourceNode node : resourceManager.getResources()) {

            TextureRegion frame = frameFor(node);
            float scale = scaleFor(node);

            if (frame == null) {
                drawFallback(node);
                continue;
            }

            float width = frame.getRegionWidth() * scale;
            float height = frame.getRegionHeight() * scale;

            batch.draw(
                frame,
                node.getX() + node.getWidth() / 2f - width / 2f,
                node.getY(),
                width,
                height
            );
        }

        batch.end();
    }

    private TextureRegion frameFor(ResourceNode node) {

        if (node.getType() == ResourceNode.ResourceType.ARBOL) {

            FrameSet set = node.agotado() ? treeStump : treeFull;

            return set.frame(0);
        }

        FrameSet set = mineralFrames.get(node.getType());

        if (set == null || set.isEmpty()) {
            return null;
        }

        int last = set.size() - 1;

        if (node.agotado() || last == 0) {
            return set.frame(last);   // ultimo frame (restos)
        }

        float progress = 1f - (float) node.getResources() / node.getInitialResources();

        int index = Math.min((int) (progress * last), last - 1);

        return set.frame(index);
    }

    private float scaleFor(ResourceNode node) {

        if (node.getType() == ResourceNode.ResourceType.ARBOL) {

            return (node.agotado() ? treeStump : treeFull).getScale();
        }

        FrameSet set = mineralFrames.get(node.getType());

        return set == null ? 1f : set.getScale();
    }

    // Sin sprite: rectangulo de color (como antes)
    private void drawFallback(ResourceNode node) {

        if (node.agotado()) {
            return;
        }

        switch (node.getType()) {

            case ARBOL:
                batch.setColor(Color.GREEN);
                break;

            case ROCA:
                batch.setColor(Color.GRAY);
                break;

            default:
                batch.setColor(Color.YELLOW);
                break;
        }

        batch.draw(pixel, node.getX(), node.getY(), node.getWidth(), node.getHeight());
        batch.setColor(Color.WHITE);
    }

    public void dispose() {

        batch.dispose();
        pixel.dispose();

        for (FrameSet set : mineralFrames.values()) {
            set.dispose();
        }

        treeFull.dispose();
        treeStump.dispose();
    }
}
