package com.example.movielistapp;

import static com.example.movielistapp.R.id.bottomNavigationView;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class FavouriteActivity extends AppCompatActivity implements PosterAdapter.OnPosterClickListener {

    private RecyclerView recyclerView;
    private PosterAdapter adapter;
    private MovieDatabaseHelper dbHelper;
    private ArrayList<Movie> favoriteMovies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourite);

        recyclerView = findViewById(R.id.recyclerViewFav);
        dbHelper = new MovieDatabaseHelper(this);

        // 🔹 Setup Bottom Navigation
        BottomNavigationView bottomNav = findViewById(bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_favorite); // highlight current tab

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_recycle) {
                startActivity(new Intent(this, RecycleBinActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_favorite) {
                // already here
                return true;
            }else if ( id == R.id.nav_suggestions){
                startActivity(new Intent(this, SuggestionActivity.class));
                overridePendingTransition(0,0);
                return true;
            }
            return false;
        });

        // 🔹 Load favorites initially
        loadFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshFavorites();
    }

    private void loadFavorites() {
        favoriteMovies = dbHelper.getFavoriteMovies();
        adapter = new PosterAdapter(this, favoriteMovies, this);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // 2 posters per row
        recyclerView.setAdapter(adapter);
    }

    private void refreshFavorites() {
        ArrayList<Movie> updatedList = dbHelper.getFavoriteMovies();
        favoriteMovies.clear();
        favoriteMovies.addAll(updatedList);
        adapter.notifyDataSetChanged();
    }

    // 🎬 Poster Click → Optional detail page
    @Override
    public void onPosterClick(Movie movie) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra("MOVIE_ID", movie.getId());
        startActivity(intent);
    }

    // ❤️ Favorite Click → Remove instantly if un-favorited
    @Override
    public void onFavoriteClick(Movie movie) {
        if (!movie.isFavorite()) {
            dbHelper.toggleFavorite(movie.getId(), false);

            int index = favoriteMovies.indexOf(movie);
            if (index != -1) {
                favoriteMovies.remove(index);
                adapter.notifyItemRemoved(index);
            }
        }
    }
}
