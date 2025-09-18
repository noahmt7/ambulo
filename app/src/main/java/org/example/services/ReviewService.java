package org.example.services;

import javafx.collections.ObservableList;
import javafx.stage.FileChooser;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.gui.InvalidInputException;
import org.example.models.Review;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ReviewService {

    private final SystemManager systemManager;
    private Path selectedImage;
    ArrayList<Integer> sightings = new ArrayList<>();
    HashMap<String, Integer> species = new HashMap<>();
    int newReviewHours;
    int newReviewMinutes;

    /**
     * Constructor for ReviewService
     * @param systemManager Ambulo's SystemManager
     */
    public ReviewService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }


    public String checkDuration(String hours, String minutes) {
        int hour;
        int minute;

        String inputHours = hours.trim();
        String inputMinutes = minutes.trim();

        try {
            try {
                if (inputHours.isEmpty()) {
                    inputHours = "0";
                }
                if (inputMinutes.isEmpty()) {
                    inputMinutes = "0";
                }
                hour = Integer.parseInt(inputHours);
                minute = Integer.parseInt(inputMinutes);
            } catch (NumberFormatException e) {
                System.out.println("Invalid hours or minutes");
                throw new InvalidInputException("Hours and minutes must be integers");
            }

            if (hour < 0 || minute < 0 || hour > 1000 || minute > 59) {
                System.out.println("Invalid hours or minutes");
                throw new InvalidInputException("Hours must be between 0 and 1000. Minutes between 0 and 59");
            }

            if (hour == 0 && minute == 0) {
                System.out.println("Walk must take at least 1 minute");
                throw new InvalidInputException("Walk must take at least 1 minute");
            }
            newReviewHours = hour;
            newReviewMinutes = minute;
            return null;

        } catch (InvalidInputException e) {
            return e.getMessage();
        }
    }


    public String checkComment(String comment) {
        try {
            if (comment.strip().length() < 4) {
                System.out.println("Please enter something for the review comment");
                throw new InvalidInputException("Please enter at least 4 non-whitespace characters for your comment");
            }
            if (comment.length() >= 200) {
                System.out.println("Invalid comment: Comment is too long");
                throw new InvalidInputException("Invalid comment: Comment must be less than 200 characters");
            }
            return null;
        } catch (InvalidInputException e) {
            return e.getMessage();
        }
    }

    public void processReview(String hours, String minutes, double sliderStars, String comment, int trackId) {
        int duration = newReviewHours * 60 + newReviewMinutes;
        String username = SystemManager.getInstance().getUser().getUsername();
        String imageURL;
        if (selectedImage != null) {
            imageURL = selectedImage.getFileName().toString();
        } else {
            imageURL = "defaultReview.jpg";
        }
        String[] sightings = new String[]{};
        int stars = (int)sliderStars;
        Review newReview = new Review(username, stars, imageURL, comment, duration, sightings);
        String[] imageSplit = imageURL.split("\\.");
        String imageType = imageSplit[imageSplit.length - 1];
        imageType = "." + imageType;
        int newReviewId = writeReviewtoDatabase(newReview, imageType, trackId);
        if (!imageURL.equals("defaultReview.jpg")) {
            SupabaseBuckets.bucketPost(selectedImage, imageType, newReviewId);
            System.out.println("Review image uploaded to bucket");
        } else {
            System.out.println("Default image used");
        }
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
            String[] arr = new String[0];
            Review review = new Review(
                    reviewRow.getInt("id"),
                    reviewRow.getString("username"),
                    reviewRow.getInt("stars"),
                    reviewRow.getString("image"),
                    reviewRow.getString("text"),
                    numLikes,
                    reviewRow.getBoolean("liked"),
                    reviewRow.getBoolean("flagged"),
                    reviewRow.getBoolean("hidden"),
                    0,
                    arr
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
     * Calls the relevant query and increments/decrements the number of likes
     * @param review the relevant Review object
     */
    public void updateReviewLikeStatus(Review review) {
        String userId = systemManager.getInstance().getUser().getId();
        if (review.getLikedByUser()) {
            SupabaseAuthHelper.javaUnlikeReview(review.getId(), userId);
            review.decrementNumLikes();
        } else {
            SupabaseAuthHelper.javaLikeReview(review.getId(), userId);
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

    public boolean underUploadSize() {
        boolean result = true;
        try {
            long sizeInBytes = Files.size(selectedImage);

            // 2MB = 2 * 1024 * 1024 bytes
            if (sizeInBytes > 2 * 1024 * 1024) {
                System.out.println("File is larger than 2MB");
                result = false;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return result;
    }

    public void resetSelectedImage() {
        this.selectedImage = null;
    }

}
