package com.example.memorycardgame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        // Inisialisasi tombol dan teks
        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnExit = findViewById(R.id.btnExit);
        TextView tvHighScore = findViewById(R.id.tvHighScore);

        // Ambil skor tertinggi dari SharedPreferences
        SharedPreferences prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        int highScore = prefs.getInt("high_score", 0);
        tvHighScore.setText("Skor Tertinggi: " + highScore);

        // Tombol Play: Pindah ke menu level
        btnPlay.setOnClickListener(view -> {
            Intent intent = new Intent(MainMenuActivity.this, LevelSelectionActivity.class);
            startActivity(intent);
        });

        // Tombol Exit: Keluar dari aplikasi
        btnExit.setOnClickListener(view -> {
            finishAffinity();
        });
    }
}
