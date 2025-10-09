package org.example.models;

import java.util.ArrayList;

public class Review {
    private int id;
    private String trackName;
    private String username;
    private int stars;
    private String imageURL;
    private String text;
    private int track;
    private int numLikes;
    private int numFlags;
    private boolean likedByUser;
    private boolean flaggedByUser;
    private boolean isHidden;
    private int duration;
    private ArrayList<Sighting> tags;


    /**
     * Constructor for encapsulating Review objects fetched from the database which may have non-default values for
     * properties such as numLikes, numFlags etc.
     * Explanation of the parameters are as follows:
     * - id the id which the Review is associated with in the Database
     * - username the username of this Review's author
     * - stars the number of stars (rating) of the Track this Review is about
     * - imageURL the image URL for this Review
     * - text the content of this Review
     * - duration the duration of the walk that is being reviewed
     * - numLikes the number of likes this review has
     * - numFlags the number of flags this review has
     * - likedByUser true if the user has liked this post. False otherwise
     * - flaggedByUser true if the user has flagged this post. False otherwise
     * - isHidden true if the review is hidden due to high number of flags. False otherwise
     * - tags An ArrayList of Sightings which are attached to this review
     * - track An integer track id which the review is associated with
     */
    public Review(Builder builder) {
        // This constructor is for fetching already existing reviews from the database
        this.id = builder.id;
        this.trackName = builder.trackName;
        this.username = builder.username;
        this.stars = builder.stars;
        this.imageURL = builder.imageURL;
        this.text = builder.text;
        this.duration = builder.duration;
        this.numLikes = builder.numLikes;
        this.numFlags = builder.numFlags;
        this.likedByUser = builder.likedByUser;
        this.flaggedByUser = builder.flaggedByUser;
        this.isHidden = builder.isHidden;
        this.tags = builder.tags;
        this.track = builder.track;
    }


    public static class Builder {
        private int id = 1;
        private String trackName = null;
        private String username = null;
        private int stars = 0;
        private String imageURL = null;
        private String text = null;
        private int numLikes = 0;
        private int numFlags = 0;
        private boolean likedByUser = false;
        private boolean flaggedByUser = false;
        private boolean isHidden = false;
        private int duration = 1;
        private ArrayList<Sighting> tags = new ArrayList<>();
        private int track = 1;

        public Builder id(int id) {this.id = id; return this;}
        public Builder trackName(String trackName) {this.trackName = trackName; return this;}
        public Builder username(String username) {this.username = username; return this;}
        public Builder stars(int stars) {this.stars = stars; return this;}
        public Builder imageURL(String imageURL) {this.imageURL = imageURL; return this;}
        public Builder text(String text) {this.text = text; return this;}
        public Builder numLikes(int numLikes) {this.numLikes = numLikes; return this;}
        public Builder numFlags(int numFlags) {this.numFlags = numFlags; return this;}
        public Builder likedByUser(boolean likedByUser) {this.likedByUser = likedByUser; return this;}
        public Builder flaggedByUser(boolean flaggedByUser) {this.flaggedByUser = flaggedByUser; return this;}
        public Builder isHidden(boolean isHidden) {this.isHidden = isHidden; return this;}
        public Builder duration(int duration) {this.duration = duration; return this;}
        public Builder tags(ArrayList<Sighting> tags) {this.tags = tags; return this;}
        public Review build() {return new Review(this);}
        public Builder track(int track) {this.track = track; return this;}
    }

    /**
     * Getter for Review ID
     * @return this Review's ID
     */
    public int getId() {
        return id;
    }

    /**
     * Getter for track name
     * @return the track name
     */
    public String getTrackName() {
        return trackName;
    }

    /**
     * Getter for Review author's username
     * @return this Review's author's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for Review rating (number of stars)
     * @return this Review's rating
     */
    public int getStars() {
        return stars;
    }

    /**
     * Getter for Review image URL
     * @return this Review's image URL
     */
    public String getImageURL() {
        return imageURL;
    }
    public void setImageURL(String imageURL) {this.imageURL = imageURL;}

    /**
     * Getter for Review content
     * @return this Review's content
     */
    public String getText() {
        return text;
    }

    /**
     * Getter for Review number of likes
     * @return this Review's number of likes
     */
    public int getNumLikes() {
        return numLikes;
    }

    /**
     * Setter for numLikes variable
     * @param numLikes the value numLikes should be set to
     */
    public void setNumLikes(int numLikes) {this.numLikes = numLikes;}

    /**
     * Getter for number of flags
     * @return the number of flags for the review
     */
    public int getNumFlags() {
        return numFlags;
    }

    /**
     * Increments number of likes for Review object by 1
     */
    public void incrementNumLikes() {this.numLikes++;}

    /**
     * Decrements number of likes for Review object by 1
     */
    public void decrementNumLikes() {if (this.numLikes > 0) {this.numLikes--;}}

    /**
     * Getter for likedByUser variable
     * @return likedByUser
     */
    public boolean getLikedByUser() {return this.likedByUser;}

    /**
     * Setter for likedByUser
     * @param likedByUser the new boolean value getting set to this.likedByUser
     */
    public void setLikedByUser(boolean likedByUser) {this.likedByUser = likedByUser;}

    /**
     * Getter for flaggedByUser variable
     * @return flaggedByUser
     */
    public boolean getFlaggedByUser() {return this.flaggedByUser;}

    /**
     * Setter for flaggedByUser
     * @param flaggedByUser the new boolean value getting set to this.flaggedByUser
     */
    public void setFlaggedByUser(boolean flaggedByUser) {this.flaggedByUser = flaggedByUser;}

    /**
     * Getter for isHidden variable
     * @return isHidden
     */
    public boolean getHidden() {return this.isHidden;}

    /**
     * Getter for tags variable
     * @return tags
     */
    public ArrayList<Sighting> getTags() {return this.tags;}

    /**
     * Getter for the duration in a review
     * @return the users duration
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Getter for the trackid for the track the review is written about
     * @return track - the integer track id related to the review
     */
    public int getTrackId() { return track; }
}

