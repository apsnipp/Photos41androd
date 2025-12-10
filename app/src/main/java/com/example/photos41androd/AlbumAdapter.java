package com.example.photos41androd;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {

    public interface OnAlbumClickListener {
        void onAlbumClick(int position);
        void onAlbumRenameClick(int position);
        void onAlbumDeleteClick(int position);
    }

    private ArrayList<Album> albums;
    private OnAlbumClickListener listener;

    public AlbumAdapter(ArrayList<Album> albums, OnAlbumClickListener listener) {
        this.albums = albums;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.album_item, parent, false);
        return new AlbumViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        holder.albumName.setText(albums.get(position).getName());

        holder.renameButton.setOnClickListener(v -> listener.onAlbumRenameClick(holder.getAdapterPosition()));
        holder.deleteButton.setOnClickListener(v -> listener.onAlbumDeleteClick(holder.getAdapterPosition()));
        holder.itemView.setOnClickListener(v -> listener.onAlbumClick(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return albums.size();
    }

    class AlbumViewHolder extends RecyclerView.ViewHolder {
        TextView albumName;
        Button renameButton;
        Button deleteButton;

        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);
            albumName = itemView.findViewById(R.id.albumNameTextView);
            renameButton = itemView.findViewById(R.id.renameAlbumButton);
            deleteButton = itemView.findViewById(R.id.deleteAlbumButton);
        }
    }
}
