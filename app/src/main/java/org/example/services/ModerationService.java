package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ModerationService {
    private final SystemManager sm;
    private final ModerationService moderationService;

    /**
     * Constructor gets ModerationService instance from SystemManager
     */
    public ModerationService() {
        this.sm = SystemManager.getInstance();
        this.moderationService = sm.getModerationService();
    }

    /**
     * Method gets all featured reviews from the database, then iterates through arraylist and builds a Review object
     * @return ArrayList of Review objects
     */
    public ArrayList<Review> getFeaturedReviews() {
        String result = SupabaseAuthHelper.javaQueryDB("get_flagged_reviews");

        ArrayList<Review> reviewsList = new ArrayList<>();
        JSONArray reviews = new JSONArray(result);
        for (int i = 0; i < reviews.length(); i++) {
            JSONObject reviewRow = reviews.getJSONObject(i);

            int reviewId = reviewRow.getInt("id");
            Review.Builder builder = new Review.Builder()
                    .id(reviewId)
                    .trackName(reviewRow.getString("name"))
                    .username(reviewRow.getString("username"))
                    .stars(reviewRow.getInt("stars"))
                    .imageURL(reviewRow.getString("image"))
                    .text(reviewRow.getString("text"))
                    .numFlags(reviewRow.getInt("num_flags"))
                    .tags(sm.getReviewService().getReviewSightings(reviewId));

            Review review = builder.build();
            reviewsList.add(review);
        }
        return reviewsList;
    }
}
