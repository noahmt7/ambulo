package org.example.models;

import java.util.ArrayList;

public class Review {
    // TODO: figure out how to store and display time posted/duration
    // TODO: Add timestamps
    private int id;
    private String username;
    private int stars;
    private String imageURL;
    private String text;
    private int numLikes;
    private boolean likedByUser;
    private boolean flaggedByUser;
    private boolean isHidden;
    private int duration;
    private ArrayList<ArrayList<String>> tags;

    /**
     * Constructor for Review
     * @param id this Review's ID
     * @param username the username of this Review's author
     * @param stars the number of stars (rating) of the Track this Review is about
     * @param imageURL the image URL for this Review
     * @param text the content of this Review
     * @param numLikes the number of Likes this review has recieved
     */
    public Review(int id, String username, int stars, String imageURL, String text, int numLikes, boolean likedByUser, boolean flaggedByUser, boolean isHidden, int duration, ArrayList<ArrayList<String>> tags) {
        this.id = id;
        this.username = username;
        this.stars = stars;
        this.imageURL = imageURL;
        this.text = text;
        this.numLikes = numLikes;
        this.likedByUser = likedByUser;
        this.flaggedByUser = flaggedByUser;
        this.isHidden = isHidden;
        this.tags = tags;
    }

    // Second constructor to avoid conflicts
    public Review(String username, int stars, String imageURL, String comment, int duration, ArrayList<ArrayList<String>> tags) {
        this.username = username;
        this.stars = stars;

        this.imageURL = imageURL;
        this.text = comment;
        this.duration = duration;
        this.tags = tags;
    }

    /**
     * Getter for Review ID
     * @return this Review's ID
     */
    public int getId() {
        return id;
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
    public ArrayList<ArrayList<String>> getTags() {return this.tags;}

    public int getDuration() {
        return duration;
    }
}

