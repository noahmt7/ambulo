package org.example.models;

public class Review {
    // TODO: figure out how to store and display time posted/duration
    // TODO: Add timestamps
    private int id;
    private String username;
    private int stars;
    private String imageURL;
    private String text;
    private int numLikes;

    private int duration;
    private String[] tags;

    /**
     * Constructor for Review
     * @param id this Review's ID
     * @param username the username of this Review's author
     * @param stars the number of stars (rating) of the Track this Review is about
     * @param imageURL the image URL for this Review
     * @param text the content of this Review
     * @param numLikes the number of Likes this review has recieved
     */
    public Review(int id, String username, int stars, String imageURL, String text, int numLikes) {
        this.id = id;
        this.username = username;
        this.stars = stars;
        // TODO: Change this to actually take the image param - when buckets are created
        //TODO: Add wildlife tags
        this.imageURL = "Images/weka_image.jpg";
        this.text = text;
        this.numLikes = numLikes;
    }

    // Second constructor to avoid conflicts
    public Review(String username, int stars, String imageURL, String comment, int duration, String[] sightings) {
        this.username = username;
        this.stars = stars;

        this.imageURL = "Images/weka_image.jpg";
        this.text = comment;
        this.duration = duration;
        this.tags = sightings;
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


    public int getDuration() {
        return duration;
    }
}

