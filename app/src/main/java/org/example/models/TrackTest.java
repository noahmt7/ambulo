package org.example.models;

public class TrackTest {
    private String trackName;
    private Double rating;
    private String wildlife;
    private String difficulty;
    private String description;
    private String length;
    private String imageURL;
    private String mapURL;

    /**
     * Constructor for Track
     * @param trackName this Track's name
     * @param rating this Track's rating
     * @param wildlife this Track's Top 3 wildlife
     * @param difficulty this Track's difficulty rating
     * @param description this Track's description
     * @param length this Track's length
     * @param imageURL this Track's imageURL
     * @param mapURL this Track's mapURL
     */
    public TrackTest(String trackName, Double rating, String wildlife, String difficulty, String description, String length, String imageURL, String mapURL) {
        this.trackName = trackName;
        this.rating = rating;
        this.wildlife = wildlife;
        this.difficulty = difficulty;
        this.description = description;
        this.length = length;
        this.imageURL = imageURL;
        this.mapURL = mapURL;
    }

    /**
     * Getter for Track name
     * @return this Track's name
     */
    public String getTrackName() {
        return trackName;
    }

    /**
     * Getter for Track rating
     * @return this Track's rating
     */
    public Double getRating() {
        return rating;
    }

    /**
     * Getter for Track top 3 wildlife
     * @return this Track's top 3 wildlife
     */
    public String getWildlife() {
        return wildlife;
    }

    /**
     * Getter for Track difficulty
     * @return this Track's difficulty
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Getter for Track description
     * @return this Track's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Getter for Track length
     * @return this Track's length
     */
    public String getLength() {
        return length;
    }

    /**
     * Getter for Track image URL
     * @return this Track's image URL
     */
    public String getImageURL() {
        return imageURL;
    }

    /**
     * Getter for Track map URL
     * @return this Track's map URL
     */
    public String getMapURL() {
        return mapURL;
    }
}
