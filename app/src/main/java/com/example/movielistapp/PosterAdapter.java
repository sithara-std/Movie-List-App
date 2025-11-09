package com.example.movielistapp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.ViewHolder> {

    private final Context context;
    private ArrayList<Movie> posters;
    private final MovieDatabaseHelper dbHelper;

    public interface OnPosterClickListener {
        void onPosterClick(Movie movie);
        void onFavoriteClick(Movie movie);
    }

    private final OnPosterClickListener listener;

    public PosterAdapter(Context context, ArrayList<Movie> posters, OnPosterClickListener listener) {
        this.context = context;
        this.posters = posters;
        this.listener = listener;
        this.dbHelper = new MovieDatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie_poster, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = posters.get(position);

        // Load poster image with Glide
        if (movie.getImageUri() != null && !movie.getImageUri().isEmpty()) {
            Glide.with(context)
                    .load(Uri.parse(movie.getImageUri()))
                    .placeholder(R.drawable.sample_poster)
                    .into(holder.ivPoster);
        } else {
            holder.ivPoster.setImageResource(R.drawable.sample_poster);
        }

        // Set favorite icon
        holder.btnFavorite.setImageResource(
                movie.isFavorite() ? R.drawable.ic_favorite : R.drawable.ic_favorite_border
        );

        // Poster click
        holder.ivPoster.setOnClickListener(v -> {
            if (listener != null) listener.onPosterClick(movie);
        });

        // Toggle favorite
        holder.btnFavorite.setOnClickListener(v -> {
            boolean newFav = !movie.isFavorite();
            movie.setFavorite(newFav);
            dbHelper.toggleFavorite(movie.getId(), newFav);
            notifyItemChanged(position);
            if (listener != null) listener.onFavoriteClick(movie);
        });
    }

    @Override
    public int getItemCount() {
        return posters.size();
    }

    public void updateData(ArrayList<Movie> newList) {
        this.posters = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        ImageButton btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            btnFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}
