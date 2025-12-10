package com.example.photos41androd;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.*;
import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private static final String FILE_NAME = "albums.ser";
    private ArrayList<Album> albums = new ArrayList<>();
    private RecyclerView recyclerView;
    private AlbumAdapter adapter;
    private Button searchPhotosButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.albumRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchPhotosButton = findViewById(R.id.searchPhotosButton);
        searchPhotosButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        loadAlbums();

        adapter = new AlbumAdapter(albums, new AlbumAdapter.OnAlbumClickListener() {
            @Override
            public void onAlbumClick(int position) {
                Intent intent = new Intent(HomeActivity.this, AlbumActivity.class);
                intent.putExtra("albumIndex", position);
                startActivity(intent);
            }

            @Override
            public void onAlbumRenameClick(int position) {
                showRenameDialog(position);
            }

            @Override
            public void onAlbumDeleteClick(int position) {
                albums.remove(position);
                saveAlbums();
                adapter.notifyDataSetChanged();
                Toast.makeText(HomeActivity.this, "Album deleted", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(adapter);

        findViewById(R.id.fab).setOnClickListener(v -> showAddAlbumDialog());
    }

    private void showAddAlbumDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("New Album");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                albums.add(new Album(name));
                saveAlbums();
                adapter.notifyDataSetChanged();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showRenameDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rename Album");

        final EditText input = new EditText(this);
        input.setText(albums.get(position).getName());
        builder.setView(input);

        builder.setPositiveButton("Rename", (dialog, which) -> {
            albums.get(position).setName(input.getText().toString().trim());
            saveAlbums();
            adapter.notifyDataSetChanged();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void saveAlbums() {
        try (ObjectOutputStream out = new ObjectOutputStream(openFileOutput(FILE_NAME, MODE_PRIVATE))) {
            out.writeObject(albums);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadAlbums() {
        try (ObjectInputStream in = new ObjectInputStream(openFileInput(FILE_NAME))) {
            albums = (ArrayList<Album>) in.readObject();
        } catch (Exception e) {
            albums = new ArrayList<>();
        }
    }
}
