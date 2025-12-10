package com.example.photos41androd;



import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.*;
import java.util.ArrayList;

public class AlbumActivity extends AppCompatActivity {

    private int albumIndex;
    private Album album;
    private ArrayList<Album> albums;
    private RecyclerView photoRecyclerView;
    private PhotoAdapter photoAdapter;
    private static final String FILE_NAME = "albums.ser";

    private final ActivityResultLauncher<Intent> photoPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();

                    // Persist read permission
                    final int takeFlags = result.getData().getFlags()
                            & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    getContentResolver().takePersistableUriPermission(imageUri, takeFlags);

                    Log.d("AlbumActivity", "Picked photo: " + imageUri.toString());

                    album.addPhoto(new Photo(imageUri));
                    saveAlbums();

                    photoAdapter.notifyItemInserted(album.getPhotos().size() - 1);
                    photoRecyclerView.scrollToPosition(album.getPhotos().size() - 1);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album);

        albumIndex = getIntent().getIntExtra("albumIndex", -1);
        loadAlbums();
        album = albums.get(albumIndex);

        TextView albumTitle = findViewById(R.id.albumTitle);
        albumTitle.setText(album.getName());

        photoRecyclerView = findViewById(R.id.photoRecyclerView);
        photoRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));

        photoAdapter = new PhotoAdapter(album.getPhotos(),
                this::onPhotoClick,
                this::onPhotoLongPress
        );

        photoRecyclerView.setAdapter(photoAdapter);

        findViewById(R.id.addPhotoButton).setOnClickListener(v -> openGallery());
    }

    private void onPhotoClick(int position) {
        Intent intent = new Intent(this, PhotoViewActivity.class);
        intent.putExtra("albumIndex", albumIndex);
        intent.putExtra("photoIndex", position);
        startActivity(intent);
    }

    private void onPhotoLongPress(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Photo?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    album.getPhotos().remove(position);
                    saveAlbums();
                    photoAdapter.notifyDataSetChanged();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        photoPickerLauncher.launch(intent);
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
