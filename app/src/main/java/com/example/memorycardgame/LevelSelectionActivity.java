package com.example.memorycardgame;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LevelSelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        findViewById(R.id.btnLevel1).setOnClickListener(view -> startGame(2)); // 2 pasang (4 kartu)
        findViewById(R.id.btnLevel2).setOnClickListener(view -> startGame(3)); // 3 pasang (6 kartu)
        findViewById(R.id.btnLevel3).setOnClickListener(view -> startGame(6)); // 6 pasang (12 kartu)
        findViewById(R.id.btnLevel4).setOnClickListener(view -> startGame(7)); // 7 pasang (14 kartu)

    }

    private void startGame(int pairCount) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("pairCount", pairCount);
        startActivity(intent);
    }
}
