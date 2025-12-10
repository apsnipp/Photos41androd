package com.example.photos41androd;

import android.net.Uri;
import java.io.Serializable;
import java.util.ArrayList;

public class Photo implements Serializable {


    /**
     * Created by Ansh Patel and Maan Patel
     * netid      aap328     and  mp1889
     */
    private String uriString;
    private ArrayList<Tag> tags;

    public Photo(Uri uri) {
        this.uriString = uri.toString();
        this.tags = new ArrayList<>();
    }
    public void addTag(String type, String value) {
        tags.add(new Tag(type, value));
    }

    public void removeTag(String type, String value) {
        tags.removeIf(tag -> tag.getType().equalsIgnoreCase(type) && tag.getValue().equalsIgnoreCase(value));
    }
    public Uri getUri() {
        return Uri.parse(uriString);
    }

    public ArrayList<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
    }
}
