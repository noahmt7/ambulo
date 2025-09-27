package org.example.services;

import javafx.scene.layout.HBox;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class LandingService {

    private final SystemManager systemManager;
    private final LandingService landingService;

    private int numFeaturedReviews;

    public LandingService(SystemManager systemManager) {
        this.systemManager = systemManager;
        this.landingService = systemManager.getLandingService();
    }

    public ArrayList<Review> getFeaturedReviews() {
        String result = SupabaseAuthHelper.javaQueryDB("test_get_featured_reviews");
        ArrayList<Review> reviewsList = new ArrayList<>();
        JSONArray reviews = new JSONArray(result);
        for (int i = 0; i < reviews.length(); i++) {
            JSONObject reviewRow = reviews.getJSONObject(i);
            int numLikes = systemManager.getReviewService().getReviewLikes(reviewRow.getInt("id"));
            int reviewId = reviewRow.getInt("id");
            Review review = new Review(
                    reviewId,
                    reviewRow.getString("username"),
                    reviewRow.getInt("stars"),
                    reviewRow.getString("image"),
                    reviewRow.getString("text"),
                    numLikes,
                    false,
                    false,
                    false,
                    0,
                    systemManager.getReviewService().getReviewSightings(reviewId)
            );
            reviewsList.add(review);
        }
        numFeaturedReviews = reviews.length();
        return reviewsList;
    }

    public int getNumFeaturedReviews() {
        return numFeaturedReviews;
    }
}
