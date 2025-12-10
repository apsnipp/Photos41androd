package com.example.photos41androd;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class PhotoViewActivity extends AppCompatActivity {

    private static final String FILE_NAME = "albums.ser";
    private ArrayList<Album> albums;
    private int albumIndex;
    private int photoIndex;
    private ImageView photoImageView;
    private TextView tagListTextView;
    private Button prevButton, nextButton, addTagButton, deleteTagButton, movePhotoButton, deletePhotoButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_view);

        photoImageView = findViewById(R.id.photoImageView);
        tagListTextView = findViewById(R.id.tagListTextView);
        prevButton = findViewById(R.id.prevButton);
        nextButton = findViewById(R.id.nextButton);
        addTagButton = findViewById(R.id.addTagButton);
        deleteTagButton = findViewById(R.id.deleteTagButton);
        movePhotoButton = findViewById(R.id.movePhotoButton);
        deletePhotoButton = findViewById(R.id.deletePhotoButton);

        albumIndex = getIntent().getIntExtra("albumIndex", -1);
        photoIndex = getIntent().getIntExtra("photoIndex", -1);

        loadAlbums();
        showPhotoAt(photoIndex);

        prevButton.setOnClickListener(v -> {
            if (photoIndex > 0) {
                showPhotoAt(--photoIndex);
            }
        });

        nextButton.setOnClickListener(v -> {
            if (photoIndex < albums.get(albumIndex).getPhotos().size() - 1) {
                showPhotoAt(++photoIndex);
            }
        });

        addTagButton.setOnClickListener(v -> showAddTagDialog());
        deleteTagButton.setOnClickListener(v -> showDeleteTagDialog());
        movePhotoButton.setOnClickListener(v -> showMovePhotoDialog());
        deletePhotoButton.setOnClickListener(v -> showDeletePhotoDialog());
    }

    private void showPhotoAt(int index) {
        Photo photo = albums.get(albumIndex).getPhotos().get(index);
        Uri uri = photo.getUri();

        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            photoImageView.setImageBitmap(bitmap);
        } catch (Exception e) {
            Log.e("PhotoViewActivity", "Failed to load image", e);
            Toast.makeText(this, "Unable to open image", Toast.LENGTH_SHORT).show();
        }

        displayTags(photo);
    }

    private void displayTags(Photo photo) {
        StringBuilder tagsBuilder = new StringBuilder();
        for (Tag tag : photo.getTags()) {
            tagsBuilder.append(tag.getType()).append(": ").append(tag.getValue()).append("\n");
        }
        tagListTextView.setText(tagsBuilder.length() > 0 ? tagsBuilder.toString() : "No tags.");
    }

    private void showAddTagDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Tag");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText typeInput = new EditText(this);
        typeInput.setHint("Tag type (person/location)");
        layout.addView(typeInput);

        EditText valueInput = new EditText(this);
        valueInput.setHint("Tag value");
        layout.addView(valueInput);

        builder.setView(layout);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String type = typeInput.getText().toString().trim().toLowerCase();
            String value = valueInput.getText().toString().trim();

            if (!(type.equals("person") || type.equals("location"))) {
                Toast.makeText(this, "Only 'person' or 'location' allowed", Toast.LENGTH_SHORT).show();
                return;
            }

            Photo photo = albums.get(albumIndex).getPhotos().get(photoIndex);
            photo.addTag(type, value);
            saveAlbums();
            displayTags(photo);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteTagDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Tag");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText typeInput = new EditText(this);
        typeInput.setHint("Tag type (person/location)");
        layout.addView(typeInput);

        EditText valueInput = new EditText(this);
        valueInput.setHint("Tag value");
        layout.addView(valueInput);

        builder.setView(layout);
        builder.setPositiveButton("Delete", (dialog, which) -> {
            String type = typeInput.getText().toString().trim().toLowerCase();
            String value = valueInput.getText().toString().trim();

            Photo photo = albums.get(albumIndex).getPhotos().get(photoIndex);
            photo.removeTag(type, value);
            saveAlbums();
            displayTags(photo);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showMovePhotoDialog() {
        if (albums.size() <= 1) {
            Toast.makeText(this, "No other albums to move to", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> targetAlbumNames = new ArrayList<>();
        for (int i = 0; i < albums.size(); i++) {
            if (i != albumIndex) {
                targetAlbumNames.add(albums.get(i).getName());
            }
        }

        String[] albumNames = targetAlbumNames.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Move Photo To:")
                .setItems(albumNames, (dialog, which) -> {
                    int targetIndex = getAlbumIndexByName(albumNames[which]);
                    if (targetIndex != -1) {
                        Photo photo = albums.get(albumIndex).getPhotos().remove(photoIndex);
                        albums.get(targetIndex).getPhotos().add(photo);
                        saveAlbums();
                        Toast.makeText(this, "Moved to " + albumNames[which], Toast.LENGTH_SHORT).show();
                        finish(); // go back
                    }
                })
                .show();
    }

    private void showDeletePhotoDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Photo")
                .setMessage("Are you sure you want to delete this photo?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    albums.get(albumIndex).getPhotos().remove(photoIndex);
                    if (albums.get(albumIndex).getPhotos().isEmpty()) {
                        Toast.makeText(this, "No photos left in this album.", Toast.LENGTH_SHORT).show();
                        saveAlbums();
                        finish();
                        return;
                    }
                    photoIndex = Math.max(0, photoIndex - 1);
                    saveAlbums();
                    showPhotoAt(photoIndex);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int getAlbumIndexByName(String name) {
        for (int i = 0; i < albums.size(); i++) {
            if (albums.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    private void saveAlbums() {
        try (ObjectOutputStream out = new ObjectOutputStream(openFileOutput(FILE_NAME, MODE_PRIVATE))) {
            out.writeObject(albums);
        } catch (Exception e) {
            Log.e("PhotoViewActivity", "Failed to save albums", e);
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
