package edu.hitsz.aircraftwar2026.music;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

import edu.hitsz.aircraftwar2026.R;

/**
 * 背景音乐播放器（MediaPlayer 封装）：普通 BGM 与 Boss BGM 互斥，同一时刻只会有一个在播放。
 * <p>
 * 所有方法须在主线程调用（由 {@link AudioController} 保证）。只持有 ApplicationContext，不持有 Activity。
 */
public class MyMediaPlayer {

    private static final String TAG = "MyMediaPlayer";

    /** 当前应当播放的曲目（与是否暂停无关） */
    public enum Track {
        NONE, NORMAL, BOSS
    }

    private final Context appContext;
    private MediaPlayer player;
    private Track track = Track.NONE;
    private boolean paused = false;
    private boolean enabled;

    public MyMediaPlayer(Context context, boolean enabled) {
        this.appContext = context.getApplicationContext();
        this.enabled = enabled;
    }

    /** 播放普通 BGM（循环） */
    public void playBgm() {
        switchTrack(Track.NORMAL);
    }

    /** 播放 Boss BGM（循环），同时停掉普通 BGM */
    public void playBossBgm() {
        switchTrack(Track.BOSS);
    }

    /** 停止所有 BGM */
    public void stop() {
        switchTrack(Track.NONE);
    }

    /** 页面不可见时暂停，保留播放进度 */
    public void pause() {
        paused = true;
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    /** 页面恢复时继续当前曲目 */
    public void resume() {
        paused = false;
        if (enabled && player != null && !player.isPlaying()) {
            player.start();
        }
    }

    /** 开关音乐；关闭时释放播放器，打开时按当前曲目重新播放 */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        Track current = track;
        releasePlayer();
        track = current;
        if (enabled && current != Track.NONE) {
            createPlayer(current);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** 彻底释放资源 */
    public void release() {
        releasePlayer();
        track = Track.NONE;
    }

    private void switchTrack(Track target) {
        releasePlayer();
        track = target;
        if (enabled && target != Track.NONE) {
            createPlayer(target);
        }
    }

    private void createPlayer(Track target) {
        int resId = target == Track.BOSS ? R.raw.bgm_boss : R.raw.bgm;
        MediaPlayer mp = MediaPlayer.create(appContext, resId);
        if (mp == null) {
            Log.e(TAG, "创建 MediaPlayer 失败: " + target);
            return;
        }
        mp.setLooping(true);
        player = mp;
        if (!paused) {
            mp.start();
        }
    }

    private void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
