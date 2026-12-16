package com.goworigins.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.goworigins.player.CharacterType;

public class AudioManager {

    // Archivos opcionales: si no existen, el juego sigue funcionando
    private static final String COMBAT_MUSIC = "audio/music/combat.mp3";
    private static final String LAUFEY_ATTACK = "audio/sfx/characters/laufey/attack.wav";
    private static final String LAUFEY_HIT = "audio/sfx/characters/laufey/damage.wav";

    private static final float COMBAT_FADE_SECONDS = 1.2f;

    private Music backgroundMusic;
    private Music combatMusic;       // opcional

    private Sound attackSound;
    private Sound buildSound;

    private Sound playerHitSound;
    private Sound enemyAttackSound;
    private Sound enemyHitSound;
    private Sound enemyDeathSound;

    private Sound laufeyAttackSound; // opcional
    private Sound laufeyHitSound;    // opcional

    private float volume = 1f;
    private boolean muted = false;

    // 0 = musica normal, 1 = musica de combate
    private boolean combat = false;
    private float combatBlend = 0f;

    public AudioManager(String musicPath) {

        backgroundMusic =
            Gdx.audio.newMusic(Gdx.files.internal(musicPath));

        attackSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/characters/kratos/attack.wav")
            );

        buildSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/builds/shelter.wav")
            );

        playerHitSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/characters/kratos/damage.wav")
            );

        enemyAttackSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/enemies/draugr/attack.wav")
            );

        enemyHitSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/enemies/draugr/damage.wav")
            );

        enemyDeathSound =
            Gdx.audio.newSound(
                Gdx.files.internal("audio/sfx/enemies/draugr/death.wav")
            );

        laufeyAttackSound = optionalSound(LAUFEY_ATTACK);
        laufeyHitSound = optionalSound(LAUFEY_HIT);

        if (Gdx.files.internal(COMBAT_MUSIC).exists()) {
            combatMusic = Gdx.audio.newMusic(Gdx.files.internal(COMBAT_MUSIC));
            combatMusic.setLooping(true);
        }

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(volume);
        backgroundMusic.play();
    }

    private Sound optionalSound(String path) {

        if (!Gdx.files.internal(path).exists()) {
            return null;
        }

        return Gdx.audio.newSound(Gdx.files.internal(path));
    }

    // =========================================================
    // MUSICA DE COMBATE
    // =========================================================

    public void setCombat(boolean combat) {
        this.combat = combat;
    }

    public boolean isCombat() {
        return combat;
    }

    // Llamar cada frame: hace el cambio gradual entre las dos musicas
    public void update(float delta) {

        if (combatMusic == null) {
            return;
        }

        float target = combat ? 1f : 0f;
        float step = delta / COMBAT_FADE_SECONDS;

        if (combatBlend < target) {
            combatBlend = Math.min(target, combatBlend + step);
        } else if (combatBlend > target) {
            combatBlend = Math.max(target, combatBlend - step);
        }

        if (combatBlend > 0f && !combatMusic.isPlaying()) {
            combatMusic.play();
        }

        if (combatBlend == 0f && combatMusic.isPlaying()) {
            combatMusic.pause();
        }

        applyMusicVolume();
    }

    private void applyMusicVolume() {

        float level = muted ? 0f : volume;

        backgroundMusic.setVolume(level * (1f - combatBlend));

        if (combatMusic != null) {
            combatMusic.setVolume(level * combatBlend);
        }
    }

    // =========================================================
    // EFECTOS
    // =========================================================

    public void playAttackSound() {
        if (!muted) {
            attackSound.play(volume);
        }
    }

    // Laufey usa sus sonidos si existen; si no, los de Kratos
    public void playAttackSound(CharacterType type) {

        if (type == CharacterType.LAUFEY && laufeyAttackSound != null) {

            if (!muted) {
                laufeyAttackSound.play(volume);
            }

            return;
        }

        playAttackSound();
    }

    public void playBuildSound() {
        if (!muted) {
            buildSound.play(volume);
        }
    }

    public void playPlayerHitSound() {
        if (!muted) {
            playerHitSound.play(volume);
        }
    }

    public void playPlayerHitSound(CharacterType type) {

        if (type == CharacterType.LAUFEY && laufeyHitSound != null) {

            if (!muted) {
                laufeyHitSound.play(volume);
            }

            return;
        }

        playPlayerHitSound();
    }

    public void playEnemyAttackSound() {
        if (!muted) {
            enemyAttackSound.play(volume);
        }
    }

    public void playEnemyHitSound() {
        if (!muted) {
            enemyHitSound.play(volume);
        }
    }

    public void playEnemyDeathSound() {
        if (!muted) {
            enemyDeathSound.play(volume);
        }
    }

    public void setVolume(float volume) {

        this.volume = Math.max(
            0f,
            Math.min(volume, 1f)
        );

        applyMusicVolume();
    }

    public void increaseVolume() {
        setVolume(volume + 0.1f);
    }

    public void decreaseVolume() {
        setVolume(volume - 0.1f);
    }

    public void toggleMute() {

        muted = !muted;

        applyMusicVolume();
    }

    public boolean isMuted() {
        return muted;
    }

    public float getVolume() {
        return volume;
    }

    public void dispose() {

        backgroundMusic.dispose();

        if (combatMusic != null) {
            combatMusic.dispose();
        }

        attackSound.dispose();
        buildSound.dispose();

        playerHitSound.dispose();
        enemyAttackSound.dispose();
        enemyHitSound.dispose();
        enemyDeathSound.dispose();

        if (laufeyAttackSound != null) {
            laufeyAttackSound.dispose();
        }

        if (laufeyHitSound != null) {
            laufeyHitSound.dispose();
        }
    }
}
