package edu.hitsz.aircraftwar2026;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;

import edu.hitsz.aircraftwar2026.game.Difficulty;

/**
 * 难度选择页（启动页）：选择难度与音乐开关，经 Intent extra 传给 {@link GameActivity}。
 */
public class DifficultyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);
        MaterialSwitch soundSwitch = findViewById(R.id.switch_sound);
        bind(R.id.btn_easy, Difficulty.EASY, soundSwitch);
        bind(R.id.btn_normal, Difficulty.NORMAL, soundSwitch);
        bind(R.id.btn_hard, Difficulty.HARD, soundSwitch);
    }

    private void bind(int buttonId, Difficulty difficulty, MaterialSwitch soundSwitch) {
        findViewById(buttonId).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_DIFFICULTY, difficulty.getId());
            intent.putExtra(GameActivity.EXTRA_SOUND_ON, soundSwitch.isChecked());
            startActivity(intent);
        });
    }
}
