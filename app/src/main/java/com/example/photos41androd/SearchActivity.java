package com.example.photos41androd;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.ObjectInputStream;
import java.util.*;

public class SearchActivity extends AppCompatActivity {

    private EditText tagTypeInput1, tagTypeInput2;
    private AutoCompleteTextView tagValueInput1, tagValueInput2;
    private Spinner matchTypeSpinner;
    private Button searchButton;
    private RecyclerView resultsRecycler;

    private ArrayList<Album> albums;
    private ArrayList<SearchResult> searchResults;
    private static final String FILE_NAME = "albums.ser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        tagTypeInput1 = findViewById(R.id.tagTypeInput1);
        tagValueInput1 = findViewById(R.id.tagValueInput1);
        tagTypeInput2 = findViewById(R.id.tagTypeInput2);
        tagValueInput2 = findViewById(R.id.tagValueInput2);

        matchTypeSpinner = findViewById(R.id.matchTypeSpinner);
        searchButton = findViewById(R.id.searchButton);
        resultsRecycler = findViewById(R.id.searchResultsRecycler);

        ArrayAdapter<String> matchAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"AND", "OR"});
        matchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        matchTypeSpinner.setAdapter(matchAdapter);

        loadAlbums();
        setupAutocomplete();

        resultsRecycler.setLayoutManager(new GridLayoutManager(this, 3));

        searchButton.setOnClickListener(v -> runSearch());
    }

    private void loadAlbums() {
        try (ObjectInputStream in = new ObjectInputStream(openFileInput(FILE_NAME))) {
            albums = (ArrayList<Album>) in.readObject();
        } catch (Exception e) {
            albums = new ArrayList<>();
        }
    }

    private void setupAutocomplete() {
        Set<String> tagValues = new HashSet<>();
        for (Album album : albums) {
            for (Photo photo : album.getPhotos()) {
                for (Tag tag : photo.getTags()) {
                    tagValues.add(tag.getValue());
                }
            }
        }

        ArrayList<String> suggestions = new ArrayList<>(tagValues);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, suggestions);

        tagValueInput1.setAdapter(adapter);
        tagValueInput2.setAdapter(adapter);
    }

    private void runSearch() {
        String type1 = tagTypeInput1.getText().toString().trim().toLowerCase();
        String value1 = tagValueInput1.getText().toString().trim().toLowerCase();

        String type2 = tagTypeInput2.getText().toString().trim().toLowerCase();
        String value2 = tagValueInput2.getText().toString().trim().toLowerCase();

        String mode = matchTypeSpinner.getSelectedItem().toString();

        if (!(type1.equals("person") || type1.equals("location"))) {
            Toast.makeText(this, "Only 'person' or 'location' tags allowed in Tag 1", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!type2.isEmpty() && !(type2.equals("person") || type2.equals("location"))) {
            Toast.makeText(this, "Only 'person' or 'location' tags allowed in Tag 2", Toast.LENGTH_SHORT).show();
            return;
        }

        searchResults = new ArrayList<>();

        for (int i = 0; i < albums.size(); i++) {
            Album album = albums.get(i);
            for (int j = 0; j < album.getPhotos().size(); j++) {
                Photo photo = album.getPhotos().get(j);
                boolean hasTag1 = false, hasTag2 = false;

                for (Tag tag : photo.getTags()) {
                    String tagType = tag.getType().toLowerCase();
                    String tagValue = tag.getValue().toLowerCase();

                    if (tagType.equals(type1) && tagValue.startsWith(value1)) hasTag1 = true;
                    if (!type2.isEmpty() && tagType.equals(type2) && tagValue.startsWith(value2)) hasTag2 = true;
                }

                if ((mode.equals("AND") && hasTag1 && hasTag2) ||
                        (mode.equals("OR") && (hasTag1 || hasTag2)) ||
                        (type2.isEmpty() && hasTag1)) {
                    searchResults.add(new SearchResult(photo, i, j));
                }
            }
        }

        PhotoAdapter adapter = new PhotoAdapter(
                extractPhotos(searchResults),
                this::openPhoto,
                pos -> {}
        );
        resultsRecycler.setAdapter(adapter);
    }

    private ArrayList<Photo> extractPhotos(List<SearchResult> results) {
        ArrayList<Photo> photos = new ArrayList<>();
        for (SearchResult res : results) {
            photos.add(res.photo);
        }
        return photos;
    }

    private void openPhoto(int position) {
        SearchResult res = searchResults.get(position);
        Intent intent = new Intent(this, PhotoViewActivity.class);
        intent.putExtra("albumIndex", res.albumIndex);
        intent.putExtra("photoIndex", res.photoIndex);
        startActivity(intent);
    }

    static class SearchResult {
        Photo photo;
        int albumIndex;
        int photoIndex;

        SearchResult(Photo p, int aIdx, int pIdx) {
            this.photo = p;
            this.albumIndex = aIdx;
            this.photoIndex = pIdx;
        }
    }
}
