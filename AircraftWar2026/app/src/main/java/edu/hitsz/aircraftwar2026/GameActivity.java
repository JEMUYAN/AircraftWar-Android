package edu.hitsz.aircraftwar2026;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.FrameLayout;

import edu.hitsz.aircraftwar2026.game.Difficulty;
import edu.hitsz.aircraftwar2026.game.GameEventListener;
import edu.hitsz.aircraftwar2026.music.AudioController;
import edu.hitsz.aircraftwar2026.prop.PropType;
import edu.hitsz.aircraftwar2026.view.GameView;

/**
 * 游戏页：保持精简，只承载 GameView、音频控制器与结束界面。
 * 游戏线程的事件经 {@link GameEventListener} 回调，UI 操作通过 Handler 切回主线程。
 */
public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_DIFFICULTY = "difficulty";
    public static final String EXTRA_SOUND_ON = "sound_on";

    private static final String TAG = "GameActivity";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private AudioController audio;
    private GameView gameView;
    private View gameOverPanel;
    private TextView scoreText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        Difficulty difficulty = Difficulty.fromId(getIntent().getStringExtra(EXTRA_DIFFICULTY));
        boolean soundOn = getIntent().getBooleanExtra(EXTRA_SOUND_ON, true);
        audio = new AudioController(this, soundOn);

        gameView = new GameView(this, difficulty, new GameEventListener() {
            @Override
            public void onBulletHit() {
                audio.onBulletHit();
            }

            @Override
            public void onPropCollected(PropType type) {
                audio.onPropCollected(type);
            }

            @Override
            public void onBossSpawned() {
                audio.onBossSpawned();
            }

            @Override
            public void onBossDefeated() {
                audio.onBossDefeated();
            }

            @Override
            public void onGameOver(int score) {
                // 回调在游戏线程，UI 操作必须切回主线程
                Log.i(TAG, "游戏结束，得分 " + score);
                audio.onGameOver(score);
                mainHandler.post(() -> showGameOver(score));
            }
        });
        FrameLayout root = findViewById(R.id.game_root);
        root.addView(gameView, 0);

        gameOverPanel = findViewById(R.id.game_over_panel);
        scoreText = findViewById(R.id.tv_score);
        findViewById(R.id.btn_restart).setOnClickListener(v -> {
            gameOverPanel.setVisibility(View.GONE);
            gameView.restart();
            audio.startGame();
        });
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        audio.startGame();
    }

    private void showGameOver(int score) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        scoreText.setText(getString(R.string.game_over_score, score));
        gameOverPanel.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        audio.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        audio.onResume();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        audio.release();
        super.onDestroy();
    }
}
