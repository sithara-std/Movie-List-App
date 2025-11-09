package com.example.movielistapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecycleBinAdapter extends RecyclerView.Adapter<RecycleBinAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Movie> deletedMovies;
    private OnRecycleActionListener listener;

    // Listener interface for Restore and Delete actions
    public interface OnRecycleActionListener {
        void onRestore(Movie movie);
        void onDeletePermanent(Movie movie);
    }

    public RecycleBinAdapter(Context context, ArrayList<Movie> deletedMovies, OnRecycleActionListener listener) {
        this.context = context;
        this.deletedMovies = deletedMovies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recycle_bin_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = deletedMovies.get(position);

        // Bind data
        holder.tvTitle.setText(movie.getTitle());
        holder.tvDuration.setText(movie.getDuration());
        holder.ratingBar.setRating(movie.getRating());

        // TODO: Load actual poster image if available
        // holder.ivPoster.setImageBitmap(...);

        // Button actions
        holder.btnRestore.setOnClickListener(v -> {
            if (listener != null) listener.onRestore(movie);
        });

        holder.btnDeletePermanent.setOnClickListener(v -> {
            if (listener != null) listener.onDeletePermanent(movie);
        });
    }

    @Override
    public int getItemCount() {
        return deletedMovies.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvDuration;
        RatingBar ratingBar;
        Button btnRestore, btnDeletePermanent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            btnRestore = itemView.findViewById(R.id.btnRestore);
            btnDeletePermanent = itemView.findViewById(R.id.btnDeletePermanent);
        }
    }
}
