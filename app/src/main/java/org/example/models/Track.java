package org.example.models;

public class Track {
    private int id;
    private String name;
    private String description;
    private String difficulty;
    private int duration;
    private double longitude;
    private double latitude;
    private String imageURL;
    private int matches;

    /**
     * Constructor for Track
     * @param id The id for the track
     * @param name The name of the track
     * @param description The description for the track
     * @param difficulty The difficulty of the track
     * @param duration The duration of the track
     * @param longitude The track's longitude coordinate
     * @param latitude The track's latitude coordinate
     * @param imageURL The image URL for the track image
     * @param matches the number of species matched (when searching by species)
     */
    public Track(int id, String name, String description, String difficulty, int duration, Double longitude, Double latitude, String imageURL, Integer matches) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.duration = duration;
        this.longitude = longitude;
        this.latitude = latitude;
        this.imageURL = imageURL;
        this.matches = matches;
    }

    /**
     * Getter for Track ID
     * @return track id
     */
    public int getId() {
        return id;
    }

    /**
     * Getter for Track Name
     * @return track name
     */
    public String getName() {
        return name;
    }

    /**
     * Getter for Track Description
     * @return track description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Getter for Track Difficulty
     * @return track difficulty
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Gettter for Track Duration
     * @return track duration
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Getter for the Longitude of the Track
     * @return longitude for track
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Getter for the Latitude of the Track
     * @return latitude for track
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Getter for Track Image
     * @return track image URL
     */
    public String getImageURL() {
        return imageURL;
    }

    /**
     * Getter for Track Matches
     * this is the number of matches of species tags when searching by species
     * @return number of matches of Track
     */
    public int getMatches() { return matches; }
}