package com.example.movielistapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class RelatedVideoAdapter extends RecyclerView.Adapter<RelatedVideoAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Movie> relatedMovies;

    public RelatedVideoAdapter(Context context, ArrayList<Movie> relatedMovies) {
        this.context = context;
        // Sort movies by release year (latest first)
        if (relatedMovies != null) {
            this.relatedMovies = new ArrayList<>(relatedMovies);
            Collections.sort(this.relatedMovies, new Comparator<Movie>() {
                @Override
                public int compare(Movie m1, Movie m2) {
                    return Integer.compare(m2.getReleaseYear(), m1.getReleaseYear()); // latest first
                }
            });
        } else {
            this.relatedMovies = new ArrayList<>();
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_related_video, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = relatedMovies.get(position);

        // Load thumbnail from imageUri
        if (movie.getImageUri() != null && !movie.getImageUri().isEmpty()) {
            Glide.with(context)
                    .load(movie.getImageUri())
                    .placeholder(R.drawable.placeholder)
                    .error(R.drawable.placeholder)
                    .into(holder.thumbnail);
        } else {
            holder.thumbnail.setImageResource(R.drawable.placeholder);
        }

        // Display movie title and year
        String titleText = movie.getTitle() != null ? movie.getTitle() : "No Title";
        holder.title.setText(titleText + " (" + movie.getReleaseYear() + ")");

        // Handle trailer button click
        holder.playButton.setOnClickListener(v -> {
            String trailerUrl = movie.getTrailerUrl();

            if (trailerUrl != null && !trailerUrl.isEmpty()) {
                // Ensure YouTube link format
                if (!trailerUrl.startsWith("http")) {
                    trailerUrl = "https://www.youtube.com/watch?v=" + trailerUrl;
                }

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "Unable to open trailer link", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "Trailer not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return relatedMovies.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView thumbnail;
        final ImageButton playButton;
        final TextView title;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnail = itemView.findViewById(R.id.relatedThumbnail);
            playButton = itemView.findViewById(R.id.relatedPlayButton);
            title = itemView.findViewById(R.id.relatedTitle);
        }
    }
}
