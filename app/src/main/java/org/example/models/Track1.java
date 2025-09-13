package org.example.models;

public class Track1 {
    private int id;
    private String name;
    private String description;
    private String difficulty;
    private int duration;
    private Double longitude;
    private Double latitude;
    private String imageURL;

    public Track1(int id, String name, String description, String difficulty, int duration, Double longitude, Double latitude, String imageURL) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.duration = duration;
        this.longitude = longitude;
        this.latitude = latitude;
        this.imageURL = imageURL;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getDuration() {
        return duration;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public String getImageURL() {
        return imageURL;
    }
}