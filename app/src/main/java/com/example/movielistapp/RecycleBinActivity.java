package com.example.movielistapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem; // ✅ add this
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class RecycleBinActivity extends AppCompatActivity implements RecycleBinAdapter.OnRecycleActionListener {

    private RecyclerView recyclerView;
    private MovieDatabaseHelper db;
    private ArrayList<Movie> deletedMovies;
    private RecycleBinAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycle_bin);

        // ✅ Enable back button in ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Recycle Bin");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewDeleted);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new MovieDatabaseHelper(this);

        loadDeletedMovies();

        // ✅ Bottom Navigation setup
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_recycle); // Highlight current tab

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(RecycleBinActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_favorite) {
                startActivity(new Intent(RecycleBinActivity.this, FavouriteActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_recycle) {
                // already here
                return true;
            }else if ( id == R.id.nav_suggestions){
                startActivity(new Intent(this, SuggestionActivity.class));
                overridePendingTransition(0,0);
                return true;
            }
            return false;
        });
    }

    private void loadDeletedMovies() {
        deletedMovies = db.getDeletedMovies();
        if (deletedMovies == null) {
            deletedMovies = new ArrayList<>();
        }
        adapter = new RecycleBinAdapter(this, deletedMovies, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onRestore(Movie movie) {
        if (movie == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Restore Movie")
                .setMessage("Do you want to restore \"" + movie.getTitle() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    db.restoreMovie(movie.getId());
                    Toast.makeText(this, "Movie restored", Toast.LENGTH_SHORT).show();
                    loadDeletedMovies();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onDeletePermanent(Movie movie) {
        if (movie == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Permanently Delete")
                .setMessage("Permanently delete \"" + movie.getTitle() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    db.permanentlyDelete(movie.getId());
                    Toast.makeText(this, "Deleted permanently", Toast.LENGTH_SHORT).show();
                    loadDeletedMovies();
                })
                .setNegativeButton("No", null)
                .show();
    }

    // ✅ Handle back button click
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // go back to previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
