package com.example.movielistapp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private final Context context;
    private ArrayList<Movie> movieList;
    private final OnMovieClickListener listener;
    private final boolean isRecycleBin; // true if showing Recycle Bin screen

    // ✅ Interface for actions
    public interface OnMovieClickListener {
        void onRestore(Movie movie);   // restore movie from bin
        void onDelete(Movie movie);    // move to bin or permanently delete
        void onEdit(Movie movie);      // edit movie details
    }

    // ✅ Constructor
    public MovieAdapter(Context context, ArrayList<Movie> movieList, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.listener = listener;
        this.isRecycleBin = context instanceof RecycleBinActivity;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.tvTitle.setText(movie.getTitle());
        holder.tvDuration.setText(movie.getDuration() + " mins");
        holder.ratingBar.setRating(movie.getRating());

        // Load image using Glide
        if (movie.getImageUri() != null && !movie.getImageUri().isEmpty()) {
            Glide.with(context)
                    .load(Uri.parse(movie.getImageUri()))
                    .placeholder(R.drawable.sample_poster)
                    .into(holder.ivPoster);
        } else {
            holder.ivPoster.setImageResource(R.drawable.sample_poster);
        }

        // Buttons visibility & behavior
        if (isRecycleBin) {
            holder.btnRestore.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDeletePermanent.setImageResource(R.drawable.ic_delete_forever); // your delete icon
            holder.btnDeletePermanent.setContentDescription(context.getString(R.string.delete_permanent));
        } else {
            holder.btnRestore.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDeletePermanent.setImageResource(R.drawable.ic_delete); // normal delete icon
            holder.btnDeletePermanent.setContentDescription(context.getString(R.string.delete));
        }

        // 🗑 Delete (soft or permanent)
        holder.btnDeletePermanent.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(movie);
        });

        // ♻ Restore (only in recycle bin)
        holder.btnRestore.setOnClickListener(v -> {
            if (isRecycleBin && listener != null) listener.onRestore(movie);
        });

        // ✏️ Edit (only in main screen)
        holder.btnEdit.setOnClickListener(v -> {
            if (!isRecycleBin && listener != null) listener.onEdit(movie);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    // ✅ Refresh list dynamically
    public void updateData(ArrayList<Movie> newList) {
        this.movieList = newList;
        notifyDataSetChanged();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvDuration;
        RatingBar ratingBar;
        ImageButton btnDeletePermanent, btnRestore, btnEdit;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            btnRestore = itemView.findViewById(R.id.btnRestore);
            btnDeletePermanent = itemView.findViewById(R.id.btnDeletePermanent);
            btnEdit = itemView.findViewById(R.id.btnEdit); // 🆕 Edit button
        }
    }
}
