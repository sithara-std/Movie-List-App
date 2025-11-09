package com.example.movielistapp;

public class Movie {
    private int id;
    private String title;
    private String releaseDate;
    private String duration;
    private float rating;
    private String imageUri;
    private String category;
    private boolean favorite; // For heart icon toggle

    // ✅ New fields for trailer and year
    private int releaseYear;
    private String trailerUrl;

    // Constructor for DB records (existing movie)
    public Movie(int id, String title, String releaseDate, String duration,
                 float rating, String imageUri, String category, boolean favorite) {
        this.id = id;
        this.title = title;
        this.releaseDate = releaseDate;
        this.duration = duration;
        this.rating = rating;
        this.imageUri = imageUri;
        this.category = category;
        this.favorite = favorite;
    }

    // Constructor for adding a new movie (no ID yet)
    public Movie(String title, String releaseDate, String duration,
                 float rating, String imageUri, String category) {
        this.title = title;
        this.releaseDate = releaseDate;
        this.duration = duration;
        this.rating = rating;
        this.imageUri = imageUri;
        this.category = category;
        this.favorite = false;
    }

    // Constructor for posters (demo use)
    public Movie(String title, String imageUri) {
        this.title = title;
        this.imageUri = imageUri;
        this.favorite = false;
    }

    // ✅ Optional quick constructor for trailer use
    public Movie(String title, String imageUri, int releaseYear, String trailerUrl) {
        this.title = title;
        this.imageUri = imageUri;
        this.releaseYear = releaseYear;
        this.trailerUrl = trailerUrl;
        this.favorite = false;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getReleaseDate() { return releaseDate; }
    public String getDuration() { return duration; }
    public float getRating() { return rating; }
    public String getImageUri() { return imageUri; }
    public String getCategory() { return category; }
    public boolean isFavorite() { return favorite; }

    // ✅ New getters for release year & trailer
    public int getReleaseYear() { return releaseYear; }
    public String getTrailerUrl() { return trailerUrl; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }
    public void setDuration(String duration) { this.duration = duration; }
    public void setRating(float rating) { this.rating = rating; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public void setCategory(String category) { this.category = category; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    // ✅ New setters for release year & trailer
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }

    // Required for PosterAdapter (get drawable resource name)
    public String getPosterResName() {
        if (imageUri == null) return "ic_launcher_background";
        return imageUri.replace(".png", "").replace(".jpg", "").replace(".jpeg", "");
    }
}
