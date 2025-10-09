package org.example.services;

import javafx.stage.FileChooser;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.exceptions.InvalidInputException;
import org.example.models.Review;
import org.example.models.Sighting;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ReviewService {

    private final SystemManager systemManager;
    private Path selectedImage;
    private final ArrayList<String> sightings = new ArrayList<>();
    private final ArrayList<Integer> integerSightings = new ArrayList<>();
    private final Set<String> availableToSight = new HashSet<>();
    private final ArrayList<Sighting> species = new ArrayList<>();
    private final ArrayList<String> speciesNames = new ArrayList<>();
    private ArrayList<Review> trackReviews = new ArrayList<>();
    int newReviewHours;
    int newReviewMinutes;

    /**
     * Constructor for ReviewService
     */
    public ReviewService() {
        this.systemManager = SystemManager.getInstance();
    }

    /**
     * Constructor for ReviewService - for testing
     */
    public ReviewService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }


    public void setImage(Path imagePath) {this.selectedImage = imagePath;}

    public Path getImagePath() {
        return selectedImage;
    }

    public ArrayList<String> getSelectedSightings() {return sightings;}
    public void addSighting(String sighting) {sightings.add(sighting);}
    public void removeSighting(String sighting) {sightings.remove(sighting);}
    public void clearSightings() {sightings.clear();}

    public Set<String> getAvailableToSight() {
        return availableToSight;
    }

    public void addAvailableToSight(String sighting) {
        availableToSight.add(sighting);
    }

    public void removeAvailableToSight(String sighting) {
        availableToSight.remove(sighting);
    }

    public void setAvailableToSight(ArrayList<String> sightings) {
        availableToSight.clear();
        availableToSight.addAll(sightings);
    }

    public ArrayList<String> getSpeciesNames() {return speciesNames;}
    public void addSpeciesName(String speciesName) {speciesNames.add(speciesName);}

    public ArrayList<Sighting> getSpecies() {return species;}
    public void addSpecies(Sighting newSpecies) {species.add(newSpecies);}

    public void resetSelectedImage() {
        this.selectedImage = null;
    }

    public ArrayList<Review> getDisplayReviews() {return trackReviews;}

    /**
     * This method checks that the user input for hours and minutes field are numeric and within valid domains. The
     * custom exception (called InvalidInputException) is used to get specific error messages depending on exactly what
     * input the user had incorrect. Values for minutes and hours are then stored as class variables to prevent re-casting
     * and checking by the processReview() method
     *
     * @param hours - The text entered into the hours field
     * @param minutes - The text entered into the minutes field
     *
     * @return A string containing the error message which is sent back to the front end TrackPageController to be
     * displayed to the user.
     **/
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
                throw new InvalidInputException("Hours and minutes must be integers");
            }

            if (hour < 0 || minute < 0 || hour > 140 || minute > 59) {
                throw new InvalidInputException("Hours must be between 0 and 140. Minutes between 0 and 59");
            }

            if (hour == 0 && minute == 0) {
                throw new InvalidInputException("Walk must take at least 1 minute");
            }
            newReviewHours = hour;
            newReviewMinutes = minute;
            return null;

        } catch (InvalidInputException e) {
            return e.getMessage();
        }
    }


    /**
     * Checks the validity of the users input for the comment section on writing a review. The user must input a message
     * between length 4 and 200. Using the same custom exception, specific error messages are returned to the front end.
     *
     * @param comment - The string containing the comment the user inputted when making the review
     **/
    public String checkComment(String comment) {
        try {
            if (comment.strip().length() < 4) {
                throw new InvalidInputException("Please enter at least 4 non-whitespace characters for your comment");
            }
            if (comment.length() >= 800) {
                throw new InvalidInputException("Invalid comment: Comment must be less than 800 characters");
            }
            return null;
        } catch (InvalidInputException e) {
            return e.getMessage();
        }
    }

    /**
     * This method creates and populates a review model class with the users entered values so that it can be encapsulated
     * into a single object. The imageURL is now also processed such that we get the full image name and the file
     * extension. Both of these are passed into the writeReviewtoDatabase() and bucketPost() methods
     *
     * @param sliderStars - The number of stars given to the review by the user
     * @param comment - The comment given by the user for this review
     * @param trackId - The id of the track to which this review is linked
     **/
    public void processReview(double sliderStars, String comment, int trackId) {
        int duration = newReviewHours * 60 + newReviewMinutes;
        String username = SystemManager.getInstance().getUser().getUsername();
        String imageURL;
        if (selectedImage != null) {
            imageURL = selectedImage.getFileName().toString();
        } else {
            imageURL = "defaultReview.jpg";
        }
        int stars = (int)sliderStars;
        Review newReview = new Review.Builder()
                .duration(duration)
                .text(comment)
                .username(username)
                .imageURL(imageURL)
                .stars(stars)
                .build();
        String[] imageSplit = imageURL.split("\\.");
        String imageType = imageSplit[imageSplit.length - 1];
        imageType = "." + imageType;
        int newReviewId = writeReviewtoDatabase(newReview, imageType, trackId);
        if (!imageURL.equals("defaultReview.jpg")) {
            SupabaseBuckets.bucketPost(selectedImage, imageType, newReviewId);
        }
        // reset the selected image
        this.resetSelectedImage();
    }


    /**
     * This method is called when the user clicks the upload button. It opens the windows file explorer with a filter
     * on only the supported image types. It then assigns the selectedImage (if not null) to the selectedImage class
     * variable so that this can be used by the bucketPost() method call in processReview() method.
     **/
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
                selectedImage = null;
            } else {
                selectedImage = selected.toPath();
            }
        } else {
            selectedImage = null;
        }
    }

    /**
     * This method is used to call the Kotlin client with requests to insert the review and sighting data into the DB.
     * Note that the sightings ArrayList is converted to an array so that Kotlin can handle the object.
     *
     * @param newReview - This contains the review object of the newly made user review
     * @param imageType - This string contains the extension of the uploaded image. This is needed for the auto-generated
     *                  image naming for custom images
     * @param trackId - This trackId links the review to which track it was made on
     *
     * @return An integer containing the reviewId of this newly uploaded review. Needed for the bucket uploading and auto
     * naming generation service
     **/
    public int writeReviewtoDatabase(Review newReview, String imageType, int trackId) {
        String newReviewId = SupabaseAuthHelper.javainsertReviewDB(newReview, imageType, trackId);
        convertSightingsToInteger();
        Integer[] kotlinSightings = integerSightings.toArray(new Integer[0]);
        SupabaseAuthHelper.javainsertSightingDB(kotlinSightings, Integer.parseInt(newReviewId));
        return Integer.parseInt(newReviewId);
    }


    /**
     * This method gets all the species in the database and uses their vernacular (common) names and unpacks a JSON Array
     * to populate a species hashMap. This hashmap is needed so that a user can select a species for a sighting on their
     * review and the id of that species is uploaded into the DB (rather than just the name).
     * @param firstTime This boolean signifies if this is the first time the application has called this method. It is
     *                  only during the first time that we initialise the availableToSight list
     **/
    public void getInitialSpecies(boolean firstTime) {
        var result = SupabaseAuthHelper.javaQueryDB("get_all_species");
        JSONArray allSpecies = new JSONArray(result);

        for (int i = 0; i < allSpecies.length(); i++) {
            JSONObject speciesObject = allSpecies.getJSONObject(i);
            int speciesId = speciesObject.getInt("species_id");
            String speciesVernacularName = speciesObject.getString("vernacular");
            speciesNames.add(speciesVernacularName);
            if (firstTime) {
                availableToSight.add(speciesVernacularName);
            }
            String speciesScientificName = speciesObject.getString("scientific");

            species.add(new Sighting(speciesId, speciesVernacularName, speciesScientificName, null));
        }
    }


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
            Review review = new Review.Builder()
                    .id(reviewId)
                    .trackName(reviewRow.getString("name"))
                    .username(reviewRow.getString("username"))
                    .stars(reviewRow.getInt("stars"))
                    .imageURL(reviewRow.getString("image"))
                    .text(reviewRow.getString("text"))
                    .track(reviewRow.getInt("track"))
                    .numLikes(numLikes)
                    .likedByUser(reviewRow.getBoolean("liked"))
                    .flaggedByUser(reviewRow.getBoolean("flagged"))
                    .isHidden(reviewRow.getBoolean("hidden"))
                    .tags(getReviewSightings(reviewId))
                    .build();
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
        String userId = systemManager.getUser().getId();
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
    public void toggleFlagStatus(Review review) {
        String userId = systemManager.getUser().getId();
        if (review.getFlaggedByUser()) {
            SupabaseAuthHelper.javaUnflagReview(review.getId(), userId);
        } else {
            SupabaseAuthHelper.javaFlagReview(review.getId(), userId);
        }
    }

    /**
     * This method checks that the size of the selectedImage is less than 2MB (which is the cap for bucket images in our
     * Supabase project)
     *
     * @return A boolean which is true if the image is valid (i.e. less than 2MB in size) and false otherwise
     **/
    public boolean underUploadSize() {
        boolean result = true;
        try {
            long sizeInBytes = Files.size(selectedImage);

            // 2MB = 2 * 1024 * 1024 bytes
            if (sizeInBytes >= 2 * 1024 * 1024) {
                result = false;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return result;
    }

    /**
     * Method gets the sightings relevant to the review in the form of a ArrayList in a ArrayList
     * @param reviewId the relevant review id
     * @return ArrayList of all the sightings in the review
     */
    public ArrayList<Sighting> getReviewSightings(int reviewId) {
        String result = SupabaseAuthHelper.javaGetReviewSightings(reviewId);
        JSONArray sightings = new JSONArray(result);
        ArrayList<Sighting> tags = new ArrayList<>();
        for (int i = 0; i < sightings.length(); i++) {
            Sighting sighting = new Sighting(0, null, null, null);
            JSONObject sightingRow = sightings.getJSONObject(i);
            sighting.setVernacularName(sightingRow.getString("vernacular"));
            if (!sightingRow.isNull("te_reo_translation")) {
                sighting.setTeReoTranslation(sightingRow.getString("te_reo_translation"));
            } else {
                sighting.setTeReoTranslation("");
            }
            tags.add(sighting);
        }
        return tags;
    }

    /**
     * Method to retrieve all reviews for a track stored in the database
     * Then sort into reviews that should be visible
     * @param track the relevant track
     */
    public void getTrackReviews(Track track) {
        int trackId = track.getId();
        String sessionUsersId = systemManager.getUser().getId();
        String allReview = SupabaseAuthHelper.javaGetTrackReviews(trackId, sessionUsersId);

        ArrayList<Review> visibleReviews = new ArrayList<>();
        for (Review review : parseReviewsFromJson(allReview)) {
            if (!review.getHidden()) {
                visibleReviews.add(review);
            }
        }
        trackReviews = visibleReviews;
    }

    /**
     * This method converts the ArrayList of sightings (using the vernacular name only list) to a comma seperated
     * list which then can be displayed on the write a review page
     * @return A string containing a comma seperated list of all the user's sightings
     **/
    public String sightingsToString() {
        String result = "";
        if (sightings.size() > 5) {
            for (String sighting : sightings.subList(0, 4)) {
                result += sighting + ", ";
            }
            result = result.substring(0, result.length() - 2) + "...";
            return result;
        } else {
            for (String sighting : sightings) {
                result += sighting + ", ";
            }
            int endIndex = result.length() > 2 ? result.length() - 2 : 0;
            result = result.substring(0, endIndex);
            return result;
        }
    }

    /**
     * This method is used to convert the ArrayList of sightings (in the simple vernacular only list) to an ArrayList
     * of sightings were only the id is given. The result of this id only list is stored in the integerSightings ArrayList
     **/
    private void convertSightingsToInteger() {
        for (String sighting : sightings) {
            for (Sighting species : species) {
                if (species.getVernacularName().equals(sighting)) {
                    integerSightings.add(species.getId());
                }
            }
        }
    }

    /**
     * Method to calculate the average track duration from user reviews
     * @param trackId the given track id
     * @return the average track duration from reviews
     */
    public String getAverageTrackDuration(int trackId) {
        String supabaseResult = SupabaseAuthHelper.javaGetAverageTrackDuration(trackId);
        JSONArray result = new JSONArray(supabaseResult);
        JSONObject averageDuration = result.getJSONObject(0);
        if (averageDuration.get("averageduration") == JSONObject.NULL) {
            return "N/A";
        }
        int duration = averageDuration.getInt("averageduration");

        int days = duration / (24 * 60);
        int remainingMinutes = duration % (24 * 60);
        int hours = remainingMinutes / 60;
        int minutes = remainingMinutes % 60;

        String formatResults = "";

        if (days > 0) {
            formatResults += days + "d ";
        }
        if (hours > 0) {
            formatResults += hours + "h ";
        }
        if (minutes > 0) {
            formatResults += minutes + "m ";
        }

        if (formatResults.isEmpty()) {
            formatResults += "N/A";
        }

        return formatResults;
    }

    /**
     * Method to calculate the average track rating from user reviews
     * @param trackId the given track id
     * @return the average track rating from reviews
     */
    public String getAverageTrackRating(int trackId) {
        String supabaseResult = SupabaseAuthHelper.javaGetAverageTrackRating(trackId);
        JSONArray result = new JSONArray(supabaseResult);
        JSONObject averageRating = result.getJSONObject(0);
        if (averageRating.get("averagerating") == JSONObject.NULL) {
            return "N/A";
        }
        int rating = averageRating.getInt("averagerating");


        int MAX_STARS = 5;
        String stars = "★".repeat(rating) + "☆".repeat(MAX_STARS - rating);

        return stars;
    }

}
