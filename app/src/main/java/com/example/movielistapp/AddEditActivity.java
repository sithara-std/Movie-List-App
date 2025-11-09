package com.example.movielistapp;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class AddEditActivity extends AppCompatActivity {

    private static final int REQUEST_MEDIA_PERMISSION = 101;

    private EditText etTitle, etRelease, etDuration;
    private RatingBar ratingBar;
    private Spinner spCategory;
    private ImageView imgPoster;
    private Button btnSelectImage, btnSave, btnBack;
    private Uri selectedImageUri = null;

    private MovieDatabaseHelper dbHelper;
    private boolean isEdit = false;
    private int editMovieId = -1;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    imgPoster.setImageURI(selectedImageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etTitle = findViewById(R.id.etTitle);
        etRelease = findViewById(R.id.etRelease);
        etDuration = findViewById(R.id.etDuration);
        ratingBar = findViewById(R.id.ratingBar);
        spCategory = findViewById(R.id.spinnerCategory);
        imgPoster = findViewById(R.id.imgPoster);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        dbHelper = new MovieDatabaseHelper(this);

        String[] categories = {"Action", "Drama", "Comedy", "Sci-Fi", "Horror"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        // Check if editing existing movie
        Intent i = getIntent();
        if (i.hasExtra("movieId")) {
            isEdit = true;
            editMovieId = i.getIntExtra("movieId", -1);
            loadMovieData(editMovieId);
        }

        btnSelectImage.setOnClickListener(v -> checkAndPickImage());
        btnSave.setOnClickListener(v -> saveMovie());
        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    // ✅ Permission check for image picker
    private void checkAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_MEDIA_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_MEDIA_PERMISSION);
            } else {
                openGallery();
            }
        }
    }

    private void openGallery() {
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType("image/*");
        imagePickerLauncher.launch(i);
    }

    // ✅ Handle permission results
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_MEDIA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Permission denied. Cannot open gallery.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ✅ Save or update movie
    private void saveMovie() {
        String title = etTitle.getText().toString().trim();
        String release = etRelease.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();
        String category = (spCategory.getSelectedItem() != null)
                ? spCategory.getSelectedItem().toString()
                : "Action";
        float rating = ratingBar.getRating();

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a movie title", Toast.LENGTH_SHORT).show();
            return;
        }

        String imageUri = (selectedImageUri != null) ? selectedImageUri.toString() : "";

        if (isEdit) {
            Movie updatedMovie = new Movie(editMovieId, title, release, duration, rating, imageUri, category, false);
            dbHelper.updateMovie(updatedMovie);
            Toast.makeText(this, "Movie updated", Toast.LENGTH_SHORT).show();
        } else {
            Movie newMovie = new Movie(title, release, duration, rating, imageUri, category);
            dbHelper.addMovie(newMovie);
            Toast.makeText(this, "Movie added", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    // ✅ Load existing movie for editing
    private void loadMovieData(int id) {
        for (Movie m : dbHelper.getAllMovies()) {
            if (m.getId() == id) {
                etTitle.setText(m.getTitle());
                etRelease.setText(m.getReleaseDate());
                etDuration.setText(m.getDuration());
                ratingBar.setRating(m.getRating());
                if (m.getImageUri() != null && !m.getImageUri().isEmpty()) {
                    selectedImageUri = Uri.parse(m.getImageUri());
                    imgPoster.setImageURI(selectedImageUri);
                }
                break;
            }
        }
    }
}
