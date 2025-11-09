package com.example.movielistapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class MovieDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "movies.db";
    private static final int DATABASE_VERSION = 4; // bumped version for search support

    private static final String TABLE_MOVIES = "movies";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_RELEASE = "releaseDate";
    private static final String COL_DURATION = "duration";
    private static final String COL_RATING = "rating";
    private static final String COL_CATEGORY = "category";
    private static final String COL_IMAGE = "imageUri";
    private static final String COL_FAVORITE = "favorite";
    private static final String COL_DELETED = "deleted";

    public MovieDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_MOVIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_RELEASE + " TEXT, " +
                COL_DURATION + " TEXT, " +
                COL_RATING + " REAL, " +
                COL_CATEGORY + " TEXT, " +
                COL_IMAGE + " TEXT, " +
                COL_FAVORITE + " INTEGER DEFAULT 0, " +
                COL_DELETED + " INTEGER DEFAULT 0)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For simplicity — drop and recreate on version change
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        onCreate(db);
    }

    // ✅ Add a new movie
    public long addMovie(Movie movie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, movie.getTitle());
        cv.put(COL_RELEASE, movie.getReleaseDate());
        cv.put(COL_DURATION, movie.getDuration());
        cv.put(COL_RATING, movie.getRating());
        cv.put(COL_CATEGORY, movie.getCategory());
        cv.put(COL_IMAGE, movie.getImageUri());
        cv.put(COL_FAVORITE, movie.isFavorite() ? 1 : 0);
        cv.put(COL_DELETED, 0);
        long result = db.insert(TABLE_MOVIES, null, cv);
        db.close();
        return result;
    }

    // ✅ Update movie
    public int updateMovie(Movie movie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, movie.getTitle());
        cv.put(COL_RELEASE, movie.getReleaseDate());
        cv.put(COL_DURATION, movie.getDuration());
        cv.put(COL_RATING, movie.getRating());
        cv.put(COL_CATEGORY, movie.getCategory());
        cv.put(COL_IMAGE, movie.getImageUri());
        cv.put(COL_FAVORITE, movie.isFavorite() ? 1 : 0);
        int result = db.update(TABLE_MOVIES, cv, COL_ID + "=?", new String[]{String.valueOf(movie.getId())});
        db.close();
        return result;
    }

    // ✅ Soft delete (move to recycle bin)
    public void softDeleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DELETED, 1);
        db.update(TABLE_MOVIES, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ✅ Restore from recycle bin
    public void restoreMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DELETED, 0);
        db.update(TABLE_MOVIES, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ✅ Permanently delete
    public void permanentlyDelete(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MOVIES, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ✅ Toggle favorite
    public void toggleFavorite(int id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_MOVIES, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ✅ Get all active (not deleted) movies
    public ArrayList<Movie> getAllMovies() {
        return getMoviesByQuery("SELECT * FROM " + TABLE_MOVIES + " WHERE " + COL_DELETED + "=0 ORDER BY " + COL_TITLE + " ASC");
    }

    // ✅ Get all deleted movies (Recycle Bin)
    public ArrayList<Movie> getDeletedMovies() {
        return getMoviesByQuery("SELECT * FROM " + TABLE_MOVIES + " WHERE " + COL_DELETED + "=1 ORDER BY " + COL_TITLE + " ASC");
    }

    // ✅ Get favorite movies
    public ArrayList<Movie> getFavoriteMovies() {
        return getMoviesByQuery("SELECT * FROM " + TABLE_MOVIES + " WHERE " + COL_FAVORITE + "=1 AND " + COL_DELETED + "=0 ORDER BY " + COL_TITLE + " ASC");
    }

    // ✅ Search by title or category
    public ArrayList<Movie> searchMovies(String keyword) {
        String query = "SELECT * FROM " + TABLE_MOVIES +
                " WHERE " + COL_DELETED + "=0 AND (" +
                COL_TITLE + " LIKE ? OR " +
                COL_CATEGORY + " LIKE ?)";
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(query, new String[]{"%" + keyword + "%", "%" + keyword + "%"});

        if (c.moveToFirst()) {
            do {
                list.add(readMovieFromCursor(c));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }

    // 🔹 Common reusable query function
    private ArrayList<Movie> getMoviesByQuery(String query) {
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(query, null);

        if (c.moveToFirst()) {
            do {
                list.add(readMovieFromCursor(c));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }

    // 🔹 Helper method to convert Cursor → Movie object
    private Movie readMovieFromCursor(Cursor c) {
        return new Movie(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(COL_RELEASE)),
                c.getString(c.getColumnIndexOrThrow(COL_DURATION)),
                c.getFloat(c.getColumnIndexOrThrow(COL_RATING)),
                c.getString(c.getColumnIndexOrThrow(COL_IMAGE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getInt(c.getColumnIndexOrThrow(COL_FAVORITE)) == 1
        );
    }
}
