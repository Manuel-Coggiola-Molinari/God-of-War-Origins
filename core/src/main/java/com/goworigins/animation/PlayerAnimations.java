package com.goworigins.animation;

import com.goworigins.player.CharacterType;

public class PlayerAnimations {

    private AnimationManager idle;
    private AnimationManager walk;
    private AnimationManager attack;
    private AnimationManager damage;
    private AnimationManager death;

    private AnimationManager run;

    // Solo Kratos: Ira Espartana
    private boolean rageMode = false;
    private int rageAttackIndex = 2;   // el primer ataque en ira es el A
    private AnimationManager idleRage;
    private AnimationManager walkRage;
    private AnimationManager runRage;
    private AnimationManager damageRage;
    private AnimationManager rageActivate;
    private final AnimationManager[] attackRage = new AnimationManager[3];

    // Solo Laufey
    private AnimationManager aim;    // atacar/cargar
    private AnimationManager jump;   // Lluvia de Flechas/salto
    private AnimationManager spin;   // Lluvia de Flechas/lluviaDeFlechas

    private AnimationState currentState;

    public PlayerAnimations(CharacterType type) {
        currentState = AnimationState.IDLE;

        if (type == CharacterType.LAUFEY) {
            loadLaufey();
        } else {
            loadKratos();
        }
    }

    private void loadKratos() {
        setIdle(new AnimationManager("sprites/Characters/Kratos/idle.png", 94, 100, 0.15f));

        AnimationManager walkAnimation = new AnimationManager("sprites/Characters/Kratos/walk.png", 85, 100, 0.15f);
        setWalk(walkAnimation);

        AnimationManager attackAnimation = new AnimationManager("sprites/Characters/Kratos/attack.png", 125, 100, 0.1f);
        attackAnimation.setLooping(false);
        setAttack(attackAnimation);

        AnimationManager damageAnimation = new AnimationManager("sprites/Characters/Kratos/damage.png", 103, 100, 0.5f);
        damageAnimation.setLooping(false);
        setDamage(damageAnimation);

        AnimationManager deathAnimation = new AnimationManager("sprites/Characters/Kratos/death.png", 100, 70, 0.15f);
        deathAnimation.setLooping(false);
        setDeath(deathAnimation);

        // Correr: run.png (214x100, 2 frames)
        run = load("sprites/Characters/Kratos/run.png", 107, 100, 0.1f, true);

        // Ira Espartana
        String rage = "sprites/Characters/Kratos/spartanRage/";

        idleRage = load(rage + "idle_ira.png", 86, 100, 0.15f, true);                 // 1 frame
        walkRage = load(rage + "caminar_ira.png", 95, 100, 0.15f, true);              // 8 frames
        runRage = load(rage + "correr.PNG", 106, 100, 0.1f, true);                    // 2 frames
        damageRage = load(rage + "daño_ira.png", 82, 100, 0.5f, false);               // 1 frame
        rageActivate = load(rage + "rage.png", 99, 100, 0.15f, false);                // 4 frames (supuesto)

        // Combos de ataque A, B y C (4 frames cada uno, supuesto)
        attackRage[0] = load(rage + "attack/attackA.png", 83, 100, 0.08f, false);
        attackRage[1] = load(rage + "attack/attackB.png", 87, 100, 0.08f, false);
        attackRage[2] = load(rage + "attack/attackC.png", 82, 100, 0.08f, false);
    }

    // Carga una animacion; si el archivo no existe devuelve null (y se usa la normal)
    private AnimationManager load(String path, int frameWidth, int frameHeight, float frameDuration, boolean looping) {

        String resolved = FrameSet.resolve(path);

        if (resolved == null) {
            return null;
        }

        AnimationManager animation = new AnimationManager(resolved, frameWidth, frameHeight, frameDuration);
        animation.setLooping(looping);

        return animation;
    }

    private void loadLaufey() {

        String base = "sprites/Characters/Laufey/";

        // idle: 207x100, 3 frames
        setIdle(new AnimationManager(base + "idle.png", 69, 100, 0.2f));

        // caminar: 224x100, 4 frames
        setWalk(new AnimationManager(base + "caminar.png", 56, 100, 0.15f));

        // atacar/disparar: 148x108, 2 frames
        AnimationManager attackAnimation = new AnimationManager(base + "atacar/disparar.png", 74, 108, 0.1f);
        attackAnimation.setLooping(false);
        setAttack(attackAnimation);

        // daño: 77x100, 1 frame
        AnimationManager damageAnimation = new AnimationManager(base + "daño.png", 77, 100, 0.5f);
        damageAnimation.setLooping(false);
        setDamage(damageAnimation);

        // derrota: 106x54, 1 frame
        AnimationManager deathAnimation = new AnimationManager(base + "derrota.png", 106, 54, 0.15f);
        deathAnimation.setLooping(false);
        setDeath(deathAnimation);

        // atacar/cargar: 101x110, 1 frame (pose de punteria con click derecho)
        aim = new AnimationManager(base + "atacar/cargar.png", 101, 110, 0.15f);

        // Lluvia de Flechas/salto: 306x110, 3 frames
        jump = new AnimationManager(base + "Lluvia de Flechas/salto.png", 102, 110, 0.12f);
        jump.setLooping(false);

        // Lluvia de Flechas/lluviaDeFlechas: 558x103, 6 frames
        spin = new AnimationManager(base + "Lluvia de Flechas/lluviaDeFlechas.png", 93, 103, 0.04f);
        spin.setLooping(false);
    }

    public void setIdle(AnimationManager animation) { idle = animation; }
    public void setWalk(AnimationManager animation) { walk = animation; }
    public void setAttack(AnimationManager animation) { attack = animation; }
    public void setDamage(AnimationManager animation) { damage = animation; }
    public void setDeath(AnimationManager animation) { death = animation; }

    // En modo ira Kratos usa los sprites de la Ira Espartana
    public void setRageMode(boolean rageMode) {
        this.rageMode = rageMode;
    }

    // Pasa al siguiente ataque del combo A -> B -> C (llamar antes de setState(ATTACK))
    public void nextRageAttack() {
        rageAttackIndex = (rageAttackIndex + 1) % attackRage.length;
    }

    public AnimationManager getJumpAnimation() { return jump; }
    public AnimationManager getSpinAnimation() { return spin; }

    public void setState(AnimationState state) {

        if (currentState != state) {
            currentState = state;

            AnimationManager animation = getCurrentAnimation();

            if (animation != null) {
                animation.reset();
            }
        }
    }

    public AnimationManager getCurrentAnimation() {

        switch (currentState) {

            case WALK:
                return rageMode && walkRage != null ? walkRage : walk;

            case RUN: {
                AnimationManager running = rageMode && runRage != null ? runRage : run;

                if (running != null) {
                    return running;
                }

                return rageMode && walkRage != null ? walkRage : walk;
            }

            case ATTACK:
                if (rageMode && attackRage[rageAttackIndex] != null) {
                    return attackRage[rageAttackIndex];
                }
                return attack;

            case DAMAGE:
                return rageMode && damageRage != null ? damageRage : damage;

            case DEATH:
                return death;

            case AIM:
                return aim != null ? aim : idle;

            case RAGE_ACTIVATE:
                return rageActivate != null ? rageActivate : idle;

            case IDLE:
            default:
                return rageMode && idleRage != null ? idleRage : idle;
        }
    }

    public AnimationState getCurrentState() {
        return currentState;
    }

    public void update(float delta) {

        AnimationManager animation = getCurrentAnimation();

        if (animation != null) {
            animation.update(delta);

            if (currentState == AnimationState.ATTACK && animation.isFinished())
            { setState(AnimationState.IDLE); }

            if (currentState == AnimationState.DAMAGE && animation.isFinished())
            { setState(AnimationState.IDLE); }

            if (currentState == AnimationState.RAGE_ACTIVATE && animation.isFinished())
            { setState(AnimationState.IDLE); }
        }
    }
}
