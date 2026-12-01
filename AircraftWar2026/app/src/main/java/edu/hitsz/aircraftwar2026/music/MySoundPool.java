package edu.hitsz.aircraftwar2026.music;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;

import java.util.HashSet;
import java.util.Set;

import edu.hitsz.aircraftwar2026.R;

/**
 * 音效播放器（SoundPool 封装）：预加载短音效，低延迟、可并发。
 * <p>
 * SoundPool.play 线程安全，可在游戏线程直接调用；加载未完成的音效会被忽略。
 */
public class MySoundPool {

    private static final String TAG = "MySoundPool";

    private final SoundPool pool;
    private final int bulletHit;
    private final int bombExplosion;
    private final int getSupply;
    private final int gameOver;
    /** 已加载完成的 soundId（加载回调在另一线程，故需同步） */
    private final Set<Integer> loaded = new HashSet<>();
    private volatile boolean enabled;

    public MySoundPool(Context context, boolean enabled) {
        this.enabled = enabled;
        Context app = context.getApplicationContext();
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder().setAudioAttributes(attrs).setMaxStreams(4).build();
        pool.setOnLoadCompleteListener((sp, soundId, status) -> {
            if (status == 0) {
                synchronized (loaded) {
                    loaded.add(soundId);
                }
            } else {
                Log.w(TAG, "音效加载失败 id=" + soundId + " status=" + status);
            }
        });
        bulletHit = pool.load(app, R.raw.bullet_hit, 1);
        bombExplosion = pool.load(app, R.raw.bomb_explosion, 1);
        getSupply = pool.load(app, R.raw.get_supply, 1);
        gameOver = pool.load(app, R.raw.game_over, 1);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void playBulletHit() {
        play(bulletHit);
    }

    public void playBombExplosion() {
        play(bombExplosion);
    }

    public void playGetSupply() {
        play(getSupply);
    }

    public void playGameOver() {
        play(gameOver);
    }

    /** 释放资源 */
    public void release() {
        pool.release();
    }

    private void play(int soundId) {
        if (!enabled) {
            return;
        }
        synchronized (loaded) {
            if (!loaded.contains(soundId)) {
                return;
            }
        }
        pool.play(soundId, 1f, 1f, 1, 0, 1f);
    }
}
