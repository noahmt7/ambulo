package org.example.models;

public class Track {
    private String trackName;
    private Double rating;
    private String wildlife;
    private String difficulty;
    private String length;

    public Track(String trackName, Double rating, String wildlife, String difficulty, String length) {
        this.trackName = trackName;
        this.rating = rating;
        this.wildlife = wildlife;
        this.difficulty = difficulty;
        this.length = length;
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

    public String getLength() {
        return length;
    }
}
