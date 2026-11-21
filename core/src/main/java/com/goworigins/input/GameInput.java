package com.goworigins.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

public class GameInput extends InputAdapter {

    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    private boolean attackPressed;
    private boolean interactPressed;
    private boolean buildPressed;
    private boolean mutePressed = false;
    private boolean volumeUpPressed = false;
    private boolean volumeDownPressed = false;
    private boolean ragePressed;
    private boolean switchPressed = false;
    private boolean aiming = false;
    private boolean rightClickPressed = false;
    private int numberKey = 0;
    private int rotationRequest = 0;
    private boolean runHeld = false;

    @Override
    public boolean keyDown(int keycode) {

        switch (keycode) {
            case Input.Keys.W:
                up = true;
                break;

            case Input.Keys.S:
                down = true;
                break;

            case Input.Keys.A:
                left = true;
                break;

            case Input.Keys.D:
                right = true;
                break;

            case Input.Keys.E:
                interactPressed = true;
                break;

            case Input.Keys.B:
                buildPressed = true;
                break;

            // Z: ataque especial (Ira Espartana / Lluvia de Flechas)
            case Input.Keys.Z:
                ragePressed = true;
                break;

            case Input.Keys.TAB:
                switchPressed = true;
                break;

            // Flechas izquierda/derecha: rotar la estructura al construir
            case Input.Keys.LEFT:
                rotationRequest = 1;
                break;

            case Input.Keys.RIGHT:
                rotationRequest = -1;
                break;

            case Input.Keys.CONTROL_LEFT:
                runHeld = true;
                break;

            case Input.Keys.NUM_1:
                numberKey = 1;
                break;

            case Input.Keys.NUM_2:
                numberKey = 2;
                break;

            case Input.Keys.NUM_3:
                numberKey = 3;
                break;

            case Input.Keys.NUM_4:
                numberKey = 4;
                break;

            case Input.Keys.NUM_5:
                numberKey = 5;
                break;

            case Input.Keys.NUM_6:
                numberKey = 6;
                break;

            case Input.Keys.Y:
                mutePressed = true;
                break;

            case Input.Keys.PLUS:
                volumeUpPressed = true;
                break;

            case Input.Keys.MINUS:
                volumeDownPressed = true;
                break;
        }
        return true;
    }

    public boolean consumeBuild() {
        if (buildPressed) {
            buildPressed = false;
            return true;
        }
        return false;
    }

    public boolean consumeInteract() {
        if (interactPressed) {
            interactPressed = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {

        switch (keycode) {
            case Input.Keys.W:
                up = false;
                break;

            case Input.Keys.S:
                down = false;
                break;

            case Input.Keys.A:
                left = false;
                break;

            case Input.Keys.D:
                right = false;
                break;

            case Input.Keys.CONTROL_LEFT:
                runHeld = false;
                break;
        }

        return true;
    }

    // Ctrl izquierdo mantenido = correr
    public boolean isRunHeld() {
        return runHeld;
    }

    public boolean isUp() {
        return up;
    }

    public boolean isDown() {
        return down;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            attackPressed = true;
        }
        if (button == Input.Buttons.RIGHT) {
            aiming = true;
            rightClickPressed = true;
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            aiming = false;
        }
        return true;
    }

    // Click derecho mantenido = apuntando (Laufey)
    public boolean isAiming() {
        return aiming;
    }

    public void stopAiming() {
        aiming = false;
    }

    public boolean consumeRightClick() {
        if (rightClickPressed) {
            rightClickPressed = false;
            return true;
        }
        return false;
    }

    // 0 si no se apreto ninguna tecla numerica (1 a 6)
    public int consumeNumberKey() {
        int key = numberKey;
        numberKey = 0;
        return key;
    }

    // +1 = izquierda (antihorario), -1 = derecha (horario), 0 = nada
    public int consumeRotation() {
        int request = rotationRequest;
        rotationRequest = 0;
        return request;
    }

    public boolean consumeSwitchCharacter() {
        if (switchPressed) {
            switchPressed = false;
            return true;
        }
        return false;
    }

    public boolean consumeAttack() {
        if (attackPressed) {
            attackPressed = false;
            return true;
        }
        return false;
    }
    public boolean consumeMute() {

        if (mutePressed) {
            mutePressed = false;
            return true;
        }

        return false;
    }

    public boolean consumeVolumeUp() {

        if (volumeUpPressed) {
            volumeUpPressed = false;
            return true;
        }

        return false;
    }

    public boolean consumeVolumeDown() {

        if (volumeDownPressed) {
            volumeDownPressed = false;
            return true;
        }

        return false;
    }
    public boolean consumeRage() {

        if (ragePressed) {
            ragePressed = false;
            return true;
        }

        return false;
    }
}
