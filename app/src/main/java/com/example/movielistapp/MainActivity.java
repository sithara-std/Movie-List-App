package com.example.movielistapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private RecyclerView recyclerView, recyclerTrending;
    private FloatingActionButton fabAdd;
    private MovieAdapter movieAdapter;
    private PosterAdapter posterAdapter;
    private ArrayList<Movie> movies, filteredMovies, trendingMovies;
    private MovieDatabaseHelper dbHelper;
    private BottomNavigationView bottomNavigationView;
    private EditText searchBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerTrending = findViewById(R.id.recyclerTrending);
        fabAdd = findViewById(R.id.fabAdd);
        searchBar = findViewById(R.id.searchBar);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        dbHelper = new MovieDatabaseHelper(this);

        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        // Bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home)
                return true;
            else if (id == R.id.nav_favorite) {
                startActivity(new Intent(this, FavouriteActivity.class));
                overridePendingTransition(0,0);
                return true;
            } else if (id == R.id.nav_recycle) {
                startActivity(new Intent(this, RecycleBinActivity.class));
                overridePendingTransition(0,0);
                return true;
            } else if ( id == R.id.nav_suggestions){
                startActivity(new Intent(this, SuggestionActivity.class));
                overridePendingTransition(0,0);
                return true;
            }
            return false;
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditActivity.class))
        );

        // Search bar
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterMovies(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadMovies();
        loadTrending();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMovies();
        loadTrending();
    }

    // Vertical movie list
    private void loadMovies() {
        movies = dbHelper.getAllMovies();
        filteredMovies = new ArrayList<>(movies);
        movieAdapter = new MovieAdapter(this, filteredMovies, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);
    }

    // Horizontal trending posters (no callbacks needed)
    private void loadTrending() {
        trendingMovies = dbHelper.getAllMovies(); // Or implement trending logic
        posterAdapter = new PosterAdapter(this, trendingMovies, null); // listener = null
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerTrending.setLayoutManager(layoutManager);
        recyclerTrending.setAdapter(posterAdapter);
    }

    private void filterMovies(String query) {
        filteredMovies.clear();
        if (query.isEmpty()) filteredMovies.addAll(movies);
        else {
            for (Movie movie : movies) {
                if (movie.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        movie.getCategory().toLowerCase().contains(query.toLowerCase())) {
                    filteredMovies.add(movie);
                }
            }
        }
        movieAdapter.notifyDataSetChanged();
    }

    // MovieAdapter callbacks
    @Override
    public void onDelete(Movie movie) {
        dbHelper.softDeleteMovie(movie.getId());
        Toast.makeText(this, "Moved to Recycle Bin", Toast.LENGTH_SHORT).show();
        loadMovies();
        loadTrending();
    }

    @Override public void onRestore(Movie movie) {}
    @Override public void onEdit(Movie movie) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra("movie_id", movie.getId());
        startActivity(intent);
    }
}
