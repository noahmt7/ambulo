package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class LandingService {

    private final SystemManager sm;
    private final LandingService landingService;

    private int numFeaturedReviews;

    public LandingService() {
        this.sm = SystemManager.getInstance();
        this.landingService = sm.getLandingService();
    }

    public ArrayList<Review> getFeaturedReviews() {
        String result;
        if (SystemManager.getSignedIn()) {
            result = SupabaseAuthHelper.javaGetFeaturedReviews(sm.getUser().getId());
        } else {
            result = SupabaseAuthHelper.javaQueryDB("get_featured_reviews");
        }
        ArrayList<Review> reviewsList = new ArrayList<>();
        JSONArray reviews = new JSONArray(result);
        for (int i = 0; i < reviews.length(); i++) {
            JSONObject reviewRow = reviews.getJSONObject(i);
            int numLikes = sm.getReviewService().getReviewLikes(reviewRow.getInt("id"));
            int reviewId = reviewRow.getInt("id");
            Review.Builder builder = new Review.Builder()
                    .id(reviewId)
                    .username(reviewRow.getString("username"))
                    .stars(reviewRow.getInt("stars"))
                    .imageURL(reviewRow.getString("image"))
                    .text(reviewRow.getString("text"))
                    .numLikes(numLikes)
                    .tags(sm.getReviewService().getReviewSightings(reviewId));

            if (SystemManager.getSignedIn()) {
                builder.likedByUser(reviewRow.getBoolean("liked"));
                builder.flaggedByUser(reviewRow.getBoolean("flagged"));
            }

            Review review = builder.build();
            reviewsList.add(review);
        }
        numFeaturedReviews = reviews.length();
        return reviewsList;
    }

    public int getNumFeaturedReviews() {
        return numFeaturedReviews;
    }
}
