package com.example.photos41androd;

import java.io.Serializable;

public class Tag implements Serializable {
    private String type;  // "person" or "location"
    private String value;

    public Tag(String type, String value) {
        this.type = type.toLowerCase();
        this.value = value.toLowerCase();
    }

    public String getType() { return type; }
    public String getValue() { return value; }

    @Override
    public String toString() {
        return type + ": " + value;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Tag)) return false;
        Tag other = (Tag) obj;
        return this.type.equals(other.type) && this.value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return (type + value).hashCode();
    }
}
