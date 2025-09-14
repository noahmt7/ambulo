package org.example.services;

import javafx.stage.FileChooser;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;

public class ReviewService {

    private final SystemManager systemManager;
    private Path selectedImage;
    ArrayList<String> sightings = new ArrayList<>();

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
        String[] sightings = new String[]{};
        int stars = (int)sliderStars;
        Review newReview = new Review(username, stars, imageURL, comment, duration, sightings);
        writeReviewtoDatabase(newReview, trackId);
        SupabaseBuckets.bucketPost(selectedImage);
    }

    public void uploadImage() {
        FileChooser fc = new FileChooser();
        File selected = fc.showOpenDialog(null);
        if (selected != null) {
            selectedImage = selected.toPath();
        } else {
            selectedImage = null;
        }
    }

    public void writeReviewtoDatabase(Review newReview, int trackId) {
        String newReviewId = SupabaseAuthHelper.javainsertReviewDB(newReview, trackId);
//        SupabaseAuthHelper.javainsertSightingDB(, newReviewId);
    }

    public ArrayList<String> getSpecies() {
        ArrayList<String> species = new ArrayList<>();
        var result = SupabaseAuthHelper.javaQueryDB("get_vernacular_names");
        System.out.println(result);
        JSONArray speciesNames = new JSONArray(result);

        for (int i = 0; i < speciesNames.length(); i++) {
            species.add(speciesNames.getString(i));
        }
        System.out.println("returning all vernacular names");
        return species;
    }

    public void setImage(Path imagePath) {this.selectedImage = imagePath;}

    public Path getImagePath() {
        return selectedImage;
    }

    public void addSighting(String sighting) {sightings.add(sighting);}

    public void clearSightings() {sightings.clear();}

}
