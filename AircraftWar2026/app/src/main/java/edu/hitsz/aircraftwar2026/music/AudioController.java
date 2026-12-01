package edu.hitsz.aircraftwar2026.music;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import edu.hitsz.aircraftwar2026.game.GameEventListener;
import edu.hitsz.aircraftwar2026.prop.PropType;

/**
 * 音频门面：把游戏事件映射为 BGM / 音效，Activity 只需持有它。
 * <p>
 * 实现 {@link GameEventListener}，回调来自游戏线程；音效直接播放（SoundPool 线程安全），
 * MediaPlayer 相关操作统一 post 到主线程，避免跨线程状态竞争。
 */
public class AudioController implements GameEventListener {

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final MyMediaPlayer mediaPlayer;
    private final MySoundPool soundPool;
    /** 仅在主线程读写：当前是否处于 Boss 战，用于恢复正确曲目 */
    private boolean bossActive = false;
    private boolean released = false;

    public AudioController(Context context, boolean soundOn) {
        mediaPlayer = new MyMediaPlayer(context, soundOn);
        soundPool = new MySoundPool(context, soundOn);
    }

    /** 开始（或重新开始）一局：播放普通 BGM */
    public void startGame() {
        runOnMain(() -> {
            bossActive = false;
            mediaPlayer.playBgm();
        });
    }

    public void onPause() {
        runOnMain(mediaPlayer::pause);
    }

    public void onResume() {
        runOnMain(mediaPlayer::resume);
    }

    /** 释放所有资源，Activity.onDestroy 调用（主线程） */
    public void release() {
        released = true;
        mainHandler.removeCallbacksAndMessages(null);
        mediaPlayer.release();
        soundPool.release();
    }

    @Override
    public void onBulletHit() {
        soundPool.playBulletHit();
    }

    @Override
    public void onPropCollected(PropType type) {
        if (type == PropType.BOMB) {
            soundPool.playBombExplosion();
        } else {
            soundPool.playGetSupply();
        }
    }

    @Override
    public void onBossSpawned() {
        runOnMain(() -> {
            bossActive = true;
            mediaPlayer.playBossBgm();
        });
    }

    @Override
    public void onBossDefeated() {
        runOnMain(() -> {
            bossActive = false;
            mediaPlayer.playBgm();
        });
    }

    @Override
    public void onGameOver(int score) {
        soundPool.playGameOver();
        runOnMain(() -> {
            bossActive = false;
            mediaPlayer.stop();
        });
    }

    private void runOnMain(Runnable r) {
        mainHandler.post(() -> {
            if (!released) {
                r.run();
            }
        });
    }
}
