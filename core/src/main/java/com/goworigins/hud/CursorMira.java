package com.goworigins.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;

/**
 * Cambia el cursor del mouse por una mira (la usa Laufey al apuntar).
 * Imagen: sprites/UI/mira.png (32x32 con transparencia).
 */
public class CursorMira {

    private static final String RUTA = "sprites/UI/mira.png";

    private Cursor cursorMira;
    private boolean visible = false;

    public CursorMira() {

        try {

            Pixmap original = new Pixmap(Gdx.files.internal(RUTA));

            // El cursor exige formato RGBA8888
            Pixmap pixmap = new Pixmap(
                original.getWidth(),
                original.getHeight(),
                Pixmap.Format.RGBA8888
            );

            pixmap.drawPixmap(original, 0, 0);
            original.dispose();

            // El punto de apuntado es el centro de la imagen
            cursorMira = Gdx.graphics.newCursor(
                pixmap,
                pixmap.getWidth() / 2,
                pixmap.getHeight() / 2
            );

            pixmap.dispose();

        } catch (Exception e) {
            System.out.println("No se pudo cargar la mira (" + RUTA + "): " + e.getMessage());
            cursorMira = null;
        }
    }

    public void setVisible(boolean mostrar) {

        if (mostrar == visible || cursorMira == null) {
            return;
        }

        visible = mostrar;

        if (mostrar) {
            Gdx.graphics.setCursor(cursorMira);
        } else {
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
        }
    }

    public void dispose() {

        setVisible(false);

        if (cursorMira != null) {
            cursorMira.dispose();
            cursorMira = null;
        }
    }
}
