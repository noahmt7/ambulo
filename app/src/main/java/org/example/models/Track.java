package org.example.models;

public class Track {
    private int id;
    private String name;
    private String description;
    private String difficulty;
    private int duration;
    private Double longitude;
    private Double latitude;
    private String imageURL;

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
     */
    public Track(int id, String name, String description, String difficulty, int duration, Double longitude, Double latitude, String imageURL) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.duration = duration;
        this.longitude = longitude;
        this.latitude = latitude;
        this.imageURL = imageURL;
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
     * Formats the duration of the track
     * @return the duration of the track in day/hour/minute format
     */
    public String getFormattedDuration() {
        int days = duration / (24 * 60);
        int remainingMinutes = duration % (24 * 60);
        int hours = remainingMinutes / 60;
        int minutes = remainingMinutes % 60;

        String results = "";

        if (days > 0) {
            results += days + "d ";
        }
        if (hours > 0) {
            results += hours + "h ";
        }
        if (minutes > 0) {
            results += minutes + "m ";
        }

        if (results == "") {
            results += "N/A";
        }

        return results;
    }
}