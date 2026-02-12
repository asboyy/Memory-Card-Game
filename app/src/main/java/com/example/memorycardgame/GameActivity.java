// GameActivity.java
package com.example.memorycardgame;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.TypedValue;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;

public class GameActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView tvScore, tvTimer;
    private int pairCount;
    private ArrayList<Integer> imageList = new ArrayList<>();
    private ArrayList<ImageView> cards = new ArrayList<>();

    private ImageView firstCard, secondCard;
    private int firstImage, secondImage;
    private boolean isBusy = false;
    private int score = 0;

    private MediaPlayer soundCorrect, soundWrong;
    private Handler handler = new Handler();
    private CountDownTimer timer;
    private int timeLimit = 60000;
    private MediaPlayer winMusic;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gridLayout = findViewById(R.id.gridLayout);
        tvScore = findViewById(R.id.tvScore);
        tvTimer = findViewById(R.id.tvTimer);

        // Ambil jumlah pasangan dari Intent
        pairCount = getIntent().getIntExtra("pairCount", 2);

        // Tentukan batas waktu berdasarkan level (jumlah pasangan)
        switch (pairCount) {
            case 2: timeLimit = 20000; break;
            case 3: timeLimit = 30000; break;
            case 4: timeLimit = 45000; break;
            case 6: timeLimit = 60000; break;
        }

        soundCorrect = MediaPlayer.create(this, R.raw.correct);
        soundWrong = MediaPlayer.create(this, R.raw.wrong);

        setupGame();
        startTimer();
    }

    private void setupGame() {
        if (pairCount > 8) pairCount = 8; // Batasi maksimal pasangan

        imageList.clear();
        for (int i = 1; i <= pairCount; i++) {
            int resId = getResources().getIdentifier("img_" + i, "drawable", getPackageName());
            if (resId == 0) {
                Toast.makeText(this, "img_" + i + " tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            imageList.add(resId);
            imageList.add(resId); // Duplikat untuk pasangan
        }

        Collections.shuffle(imageList);
        int totalCards = imageList.size();
        int columnCount = (pairCount == 2) ? 2 : 3;
        int rowCount = (int) Math.ceil((double) totalCards / columnCount);

        gridLayout.removeAllViews();
        gridLayout.setColumnCount(columnCount);
        gridLayout.setRowCount(rowCount);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int marginPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()
        );

        int autoWidth = (screenWidth - ((columnCount + 1) * marginPx)) / columnCount;

        int maxCardWidth = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 64, getResources().getDisplayMetrics()
        );
        int cardWidth = Math.min(autoWidth, maxCardWidth);
        int cardHeight = (int) (cardWidth * 1.5);

        for (int i = 0; i < totalCards; i++) {
            final ImageView card = new ImageView(this);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cardWidth;
            params.height = cardHeight;
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            card.setLayoutParams(params);

            card.setImageResource(R.drawable.card_back);
            card.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.setAdjustViewBounds(true);
            card.setTag(imageList.get(i));

            card.setOnClickListener(view -> {
                if (isBusy || card == firstCard || !card.isEnabled()) return;

                flipCard(card, (int) card.getTag());

                if (firstCard == null) {
                    firstCard = card;
                    firstImage = (int) card.getTag();
                } else {
                    secondCard = card;
                    secondImage = (int) card.getTag();
                    isBusy = true;

                    handler.postDelayed(() -> {
                        if (firstImage == secondImage) {
                            soundCorrect.start();
                            firstCard.setEnabled(false);
                            secondCard.setEnabled(false);
                            score++;
                            tvScore.setText("Score: " + score + "/" + pairCount);

                            if (score == pairCount) {
                                if (timer != null) timer.cancel();
                                showWinDialog();
                            }
                        } else {
                            soundWrong.start();
                            flipCard(firstCard, R.drawable.card_back);
                            flipCard(secondCard, R.drawable.card_back);
                        }
                        firstCard = null;
                        secondCard = null;
                        isBusy = false;
                    }, 1000);
                }
            });

            cards.add(card);
            gridLayout.addView(card);
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLimit, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText("Waktu: " + (millisUntilFinished / 1000) + " detik");
            }

            @Override
            public void onFinish() {
                if (!isFinishing() && !isDestroyed()) {
                    showGameOverDialog();
                }
            }
        };
        timer.start();
    }

    private void showGameOverDialog() {
        if (isFinishing() || isDestroyed()) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View customView = getLayoutInflater().inflate(R.layout.dialog_game_over, null);
        builder.setView(customView);
        builder.setCancelable(false);
        builder.setPositiveButton("Main Lagi", (dialog, which) -> finish());
        builder.show();
    }

    private void showWinDialog() {
        if (isFinishing() || isDestroyed()) return;

        // Simpan skor tertinggi jika skor sekarang lebih tinggi
        SharedPreferences prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        int highScore = prefs.getInt("high_score", 0);

        if (score > highScore) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("high_score", score);
            editor.apply();
        }

        // Mainkan musik kemenangan
        winMusic = MediaPlayer.create(this, R.raw.win_music);
        if (winMusic != null) {
            winMusic.setOnCompletionListener(mp -> {
                mp.release(); // lepas resource setelah selesai
            });
            winMusic.start();
        }

        // Tampilkan dialog kemenangan
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View customView = getLayoutInflater().inflate(R.layout.dialog_menang, null); // diaog_menang
        builder.setView(customView);
        builder.setCancelable(false);
        builder.setPositiveButton("Main Lagi", (dialog, which) -> {
            if (winMusic != null) {
                try {
                    winMusic.stop();
                } catch (IllegalStateException ignored) {
                    // kadang tidak bisa distop jika sudah selesai otomatis
                }
                winMusic.release();
                winMusic = null;
            }
            finish();
        });
        builder.show();
    }


    private void flipCard(ImageView card, int imageRes) {
        card.animate().rotationY(90).setDuration(150).withEndAction(() -> {
            card.setImageResource(imageRes);
            card.setRotationY(-90);
            card.animate().rotationY(0).setDuration(150).start();
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        if (winMusic != null) {
            try {
                winMusic.stop();
            } catch (IllegalStateException ignored) {}
            winMusic.release();
            winMusic = null;
        }
    }


}
