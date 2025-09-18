package org.example.services;

import javafx.stage.FileChooser;
import org.checkerframework.checker.units.qual.A;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

public class ReviewService {

    private final SystemManager systemManager;
    private Path selectedImage;
    ArrayList<Integer> sightings = new ArrayList<>();
    HashMap<String, Integer> species = new HashMap<>();

    /**
     * Constructor for ReviewService
     * @param systemManager Ambulo's SystemManager
     */
    public ReviewService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public boolean checkDuration(String hours, String minutes) {
        int hour;
        int minute;

        try {
            if (hours.isEmpty()) {
                hours = "0";
            }
            if (minutes.isEmpty()) {
                minutes = "0";
            }
            hour = Integer.parseInt(hours);
            minute = Integer.parseInt(minutes);
        } catch (NumberFormatException e) {
            System.out.println("Invalid hours or minutes");
            return false;
        }

        if (hour < 0 || minute < 0 || hour > 1000 || minute > 1000) {
            System.out.println("Invalid hours or minutes");
            return false;
        }

        if (hour == 0 && minute == 0) {
            System.out.println("Walk must take at least 1 minute");
            return false;
        }

        return true;
    }


    public boolean checkComment(String comment) {
        if (comment.isEmpty()) {
            System.out.println("Please enter something for the review comment");
            return false;
        }
        if (comment.length() > 1000) {
            System.out.println("Invalid comment: Comment is too long");
            return false;
        }
        return true;
    }

    public void processReview(String hours, String minutes, double sliderStars, String comment, int trackId) {
        int duration = Integer.parseInt(hours)*60 + Integer.parseInt(minutes);
        String username = SystemManager.getInstance().getUser().getUsername();
        String imageURL;
        if (selectedImage != null) {
            imageURL = selectedImage.getFileName().toString();
        } else {
            imageURL = "defaultReview.jpg";
        }
        ArrayList<ArrayList<String>> sightings = new ArrayList<>();
        int stars = (int)sliderStars;
        Review newReview = new Review(username, stars, imageURL, comment, duration, sightings);
        String[] imageSplit = imageURL.split("\\.");
        String imageType = imageSplit[imageSplit.length - 1];
        imageType = "." + imageType;
        int newReviewId = writeReviewtoDatabase(newReview, imageType, trackId);
        SupabaseBuckets.bucketPost(selectedImage, imageType, newReviewId);
        System.out.println("Review image uploaded to bucket");
    }

    public void uploadImage() {
        FileChooser fc = new FileChooser();

        FileChooser.ExtensionFilter imageFilter =
                new FileChooser.ExtensionFilter(
                        "Image files (*.jpg, *.jpeg, *.png, *.webp)",
                        "*.jpg", "*.jpeg", "*.png", "*.webp"
                );
        fc.getExtensionFilters().add(imageFilter);

        File selected = fc.showOpenDialog(null);
        if (selected != null) {
            String filename = selected.getName().toLowerCase();
            if (!(filename.endsWith(".jpg") || filename.endsWith(".jpeg") ||
                    filename.endsWith(".png") || filename.endsWith(".webp"))) {
                System.out.println("Unsupported image format: " + filename);
                selectedImage = null;
            } else {
                selectedImage = selected.toPath();
            }
        } else {
            selectedImage = null;
        }
    }

    public int writeReviewtoDatabase(Review newReview, String imageType, int trackId) {
        String newReviewId = SupabaseAuthHelper.javainsertReviewDB(newReview, imageType, trackId);
        System.out.println(sightings);
        Integer[] kotlinSightings = sightings.toArray(new Integer[0]);
        SupabaseAuthHelper.javainsertSightingDB(kotlinSightings, Integer.parseInt(newReviewId));
        return Integer.parseInt(newReviewId);
    }

    public void getInitialSpecies() {
        var result = SupabaseAuthHelper.javaQueryDB("get_vernacular_names");
        System.out.println(result);
        JSONArray speciesNames = new JSONArray(result);

        for (int i = 0; i < speciesNames.length(); i++) {
            JSONObject speciesName = speciesNames.getJSONObject(i);

            species.put(speciesName.getString("vernacular"), speciesName.getInt("species_id"));
        }
        System.out.println("returning all vernacular names and id's");
    }


    public void setImage(Path imagePath) {this.selectedImage = imagePath;}

    public Path getImagePath() {
        return selectedImage;
    }

    public void addSighting(String sighting) {sightings.add(species.get(sighting));}

    public void clearSightings() {sightings.clear();}

    public HashMap<String, Integer> getSpecies() {return species;}

    /**
     * Method revives string of all reviews and converts it to a JSONArray then to JSONObjects,
     * and creates Review object for each review
     * @param result the String of reviews
     * @return Arraylist of Review objects
     */
    public ArrayList<Review> parseReviewsFromJson(String result) {
        ArrayList<Review> reviewsList = new ArrayList<>();
        JSONArray reviews = new JSONArray(result);

        for (int i = 0; i < reviews.length(); i++) {
            JSONObject reviewRow = reviews.getJSONObject(i);

            int numLikes = getReviewLikes(reviewRow.getInt("id"));
            int reviewId = reviewRow.getInt("id");
            Review review = new Review(
                    reviewId,
                    reviewRow.getString("username"),
                    reviewRow.getInt("stars"),
                    reviewRow.getString("image"),
                    reviewRow.getString("text"),
                    numLikes,
                    reviewRow.getBoolean("liked"),
                    reviewRow.getBoolean("flagged"),
                    reviewRow.getBoolean("hidden"),
                    0,
                    getReviewSightings(reviewId)
            );
            reviewsList.add(review);
        }
        return reviewsList;
    }

    /**
     * Method to calculate the integer value of how many likes a review has
     * @param reviewId the given review id
     * @return an integer of how many likes the review has
     */
    public int getReviewLikes(int reviewId) {
        return SupabaseAuthHelper.javaGetReviewLikes(reviewId);
    }

    /**
     * Method updates the like status of a review
     * Calls {@link #updateDatabaseLikeStatus(Review)} and {@link #updateNumLikes(Review)} helper methods
     * @param review the relevant Review object
     */
    public void toggleLikeStatus(Review review) {
        updateDatabaseLikeStatus(review);
        updateNumLikes(review);
    }

    /**
     * Helper method of {@link #toggleLikeStatus(Review)}
     * Calls relevant database function to update like count in database
     * @param review the relevant review object
     */
    public void updateDatabaseLikeStatus(Review review) {
        String userId = systemManager.getInstance().getUser().getId();
        if (review.getLikedByUser()) {
            SupabaseAuthHelper.javaUnlikeReview(review.getId(), userId);
        } else {
            SupabaseAuthHelper.javaLikeReview(review.getId(), userId);
        }
    }

    /**
     * Helper method of {@link #toggleLikeStatus(Review)}
     * Updates Review object attribute to reflect like/unlike
     * @param review the relevant review object
     */
    public void updateNumLikes(Review review) {
        if (review.getLikedByUser()) {
            review.decrementNumLikes();
        } else {
            review.incrementNumLikes();
        }
    }

    /**
     * Method updates the flag status of a review
     * Calls the relevant query
     * @param review the relevant Review object
     */
    public void updateReviewFlagStatus(Review review) {
        String userId = systemManager.getInstance().getUser().getId();
        if (review.getFlaggedByUser()) {
            SupabaseAuthHelper.javaUnflagReview(review.getId(), userId);
        } else {
            SupabaseAuthHelper.javaFlagReview(review.getId(), userId);
        }
    }

    /**
     * Method gets the sightings relevant to the review in the form of a ArrayList in a ArrayList
     * @param reviewId the relevant review id
     * @return ArrayList of all the sightings in the review
     */
    public ArrayList<ArrayList<String>> getReviewSightings(int reviewId) {
        String result = SupabaseAuthHelper.javaGetReviewSightings(reviewId);
        JSONArray sightings = new JSONArray(result);
        ArrayList<ArrayList<String>> tags = new ArrayList<>();
        for (int i = 0; i < sightings.length(); i++) {
            ArrayList<String> sighting = new ArrayList<>();
            JSONObject sightingRow = sightings.getJSONObject(i);
            sighting.add(sightingRow.getString("vernacular"));
            if (!sightingRow.isNull("te_reo_translation")) {
                sighting.add(sightingRow.getString("te_reo_translation"));
            } else {
                sighting.add("");
            }
            tags.add(sighting);
        }
        return tags;
    }

}
