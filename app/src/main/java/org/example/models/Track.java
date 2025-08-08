package org.example.models;

public class Track {
    private String trackName;
    private Double rating;
    private String wildlife;
    private String difficulty;
    private String description;
    private String length;
    private String imageURL;
    private String mapURL;

    public Track(String trackName, Double rating, String wildlife, String difficulty, String description, String length, String imageURL, String mapURL) {
        this.trackName = trackName;
        this.rating = rating;
        this.wildlife = wildlife;
        this.difficulty = difficulty;
        this.description = description;
        this.length = length;
        this.imageURL = imageURL;
        this.mapURL = mapURL;
    }

    public String getTrackName() {
        return trackName;
    }

    public Double getRating() {
        return rating;
    }

    public String getWildlife() {
        return wildlife;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getDescription() {
        return description;
    }

    public String getLength() {
        return length;
    }

    public String getImageURL() {
        return imageURL;
    }

    public String getMapURL() {
        return mapURL;
    }
}
