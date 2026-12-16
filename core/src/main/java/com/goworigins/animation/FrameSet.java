package com.goworigins.animation;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Conjunto de frames de una animacion. Carga tolerante: si falta algun archivo
 * (porque los sprites todavia se estan haciendo) el conjunto queda vacio o mas corto
 * y el juego sigue funcionando.
 */
public class FrameSet {

    private final List<TextureRegion> frames = new ArrayList<>();
    private final List<Texture> textures = new ArrayList<>();

    private float frameDuration = 0.15f;
    private float scale = 1f;
    private boolean looping = true;
    private boolean pingPong = false;

    // Tamano fijo de dibujo (0 = tamano del frame x escala) y ajuste vertical
    private float drawWidth = 0f;
    private float drawHeight = 0f;
    private float yOffset = 0f;
    private boolean centeredY = false;

    private FrameSet() {
    }

    // =========================================================
    // CARGA
    // =========================================================

    /** Devuelve la ruta que existe (prueba .png / .PNG) o null. */
    public static String resolve(String path) {

        if (Gdx.files.internal(path).exists()) {
            return path;
        }

        int dot = path.lastIndexOf('.');

        if (dot < 0) {
            return null;
        }

        String name = path.substring(0, dot);
        String ext = path.substring(dot + 1);

        String alternative = name + "."
            + (ext.equals(ext.toLowerCase()) ? ext.toUpperCase() : ext.toLowerCase());

        return Gdx.files.internal(alternative).exists() ? alternative : null;
    }

    /**
     * Archivos numerados: base.png, base1.png, base2.png... hasta que falte uno.
     * (si no existe base.png, empieza en base1.png)
     */
    public static FrameSet sequence(String basePath) {

        FrameSet set = new FrameSet();

        String first = resolve(basePath + ".png");

        if (first != null) {
            set.addFile(first);
        }

        for (int i = 1; i < 300; i++) {

            String path = resolve(basePath + i + ".png");

            if (path == null) {
                break;
            }

            set.addFile(path);
        }

        return set;
    }

    /** Lista explicita de archivos. */
    public static FrameSet files(String... paths) {

        FrameSet set = new FrameSet();

        for (String path : Arrays.asList(paths)) {

            String resolved = resolve(path);

            if (resolved != null) {
                set.addFile(resolved);
            }
        }

        return set;
    }

    /** Una sola imagen larga con frames del mismo tamano, en una fila. */
    public static FrameSet sheet(String path, int frameWidth, int frameHeight) {

        FrameSet set = new FrameSet();

        String resolved = resolve(path);

        if (resolved == null) {
            return set;
        }

        Texture texture = new Texture(Gdx.files.internal(resolved));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        set.textures.add(texture);

        TextureRegion[][] split = TextureRegion.split(texture, frameWidth, frameHeight);

        for (TextureRegion[] row : split) {
            set.frames.addAll(Arrays.asList(row));
        }

        return set;
    }

    private void addFile(String path) {

        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        textures.add(texture);
        frames.add(new TextureRegion(texture));
    }

    // =========================================================
    // CONFIGURACION (se pueden encadenar)
    // =========================================================

    public FrameSet duration(float totalSeconds) {

        if (!frames.isEmpty()) {
            frameDuration = totalSeconds / frames.size();
        }

        return this;
    }

    public FrameSet frameTime(float seconds) {
        frameDuration = seconds;
        return this;
    }

    public FrameSet loop(boolean looping) {
        this.looping = looping;
        return this;
    }

    /** Ida y vuelta: 0,1,2,3,2,1,0,1... */
    public FrameSet pingPong(boolean pingPong) {
        this.pingPong = pingPong;
        return this;
    }

    /** Dibuja siempre con este tamano (en vez del tamano del frame). */
    public FrameSet drawSize(float width, float height) {
        this.drawWidth = width;
        this.drawHeight = height;
        return this;
    }

    /** Desplaza el dibujo hacia arriba (+) o abajo (-) respecto a la base del enemigo. */
    public FrameSet yOffset(float yOffset) {
        this.yOffset = yOffset;
        return this;
    }

    /** Centra el dibujo verticalmente dentro de la caja del enemigo. */
    public FrameSet centeredY(boolean centeredY) {
        this.centeredY = centeredY;
        return this;
    }

    public float getDrawWidth() { return drawWidth; }
    public float getDrawHeight() { return drawHeight; }
    public float getYOffset() { return yOffset; }
    public boolean isCenteredY() { return centeredY; }

    public FrameSet scale(float scale) {
        this.scale = scale;
        return this;
    }

    /** Escala para que el frame tipico mida "height" de alto (usa la mediana). */
    public FrameSet toHeight(float height) {

        if (frames.isEmpty()) {
            return this;
        }

        int[] heights = new int[frames.size()];

        for (int i = 0; i < heights.length; i++) {
            heights[i] = frames.get(i).getRegionHeight();
        }

        Arrays.sort(heights);

        scale = height / heights[heights.length / 2];

        return this;
    }

    // =========================================================
    // USO
    // =========================================================

    public boolean isEmpty() {
        return frames.isEmpty();
    }

    public int size() {
        return frames.size();
    }

    public float getScale() {
        return scale;
    }

    public float getTotalDuration() {
        return frameDuration * frames.size();
    }

    public TextureRegion getFrame(float time) {

        if (frames.isEmpty()) {
            return null;
        }

        int index = (int) (time / frameDuration);

        if (looping && pingPong && frames.size() > 1) {

            int period = frames.size() * 2 - 2;
            index %= period;

            if (index >= frames.size()) {
                index = period - index;
            }

        } else if (looping) {
            index %= frames.size();
        } else {
            index = Math.min(index, frames.size() - 1);
        }

        return frames.get(index);
    }

    // Frame por numero (0 = primero); se acota al ultimo
    public TextureRegion frame(int index) {

        if (frames.isEmpty()) {
            return null;
        }

        return frames.get(Math.max(0, Math.min(index, frames.size() - 1)));
    }

    public boolean isFinished(float time) {
        return !looping && time >= getTotalDuration();
    }

    public void dispose() {

        for (Texture texture : textures) {
            texture.dispose();
        }

        textures.clear();
        frames.clear();
    }
}
