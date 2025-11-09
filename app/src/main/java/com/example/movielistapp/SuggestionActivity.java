package com.example.movielistapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SuggestionActivity extends AppCompatActivity {

    private ImageButton playTrailerButton, btnWatchlist, btnShare;
    private String trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"; // replace with your trailer URL
    private boolean isInWatchlist = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suggestion);

        playTrailerButton = findViewById(R.id.playTrailerButton);
        btnWatchlist = findViewById(R.id.btnWatchlist);
        btnShare = findViewById(R.id.btnShare);

        // Play button pulse animation
        startPulseAnimation(playTrailerButton);

        // Play trailer online
        playTrailerButton.setOnClickListener(v -> {
            if (trailerUrl != null && !trailerUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                startActivity(intent); // Opens browser or YouTube app
            } else {
                Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Watchlist button
        btnWatchlist.setOnClickListener(v -> {
            isInWatchlist = !isInWatchlist;
            Toast.makeText(this, isInWatchlist ? "Added to Watchlist" : "Removed from Watchlist", Toast.LENGTH_SHORT).show();
        });

        // Share button
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out this movie trailer: " + trailerUrl);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        // Bottom Navigation (optional if needed)
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_suggestions);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_favorite) {
                startActivity(new Intent(this, FavouriteActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_recycle) {
                startActivity(new Intent(this, RecycleBinActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_suggestions) {
                return true; // already here
            }
            return false;
        });
    }

    // Pulse animation for play button
    private void startPulseAnimation(ImageButton button) {
        ScaleAnimation pulse = new ScaleAnimation(
                1f, 1.2f, 1f, 1.2f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(800);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        button.startAnimation(pulse);
    }
}
