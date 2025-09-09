package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProfileService {
    private final SystemManager systemManager;

    public ProfileService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public ArrayList<Review> getUserReviews(String id) {
        ArrayList<Review> reviewsList = new ArrayList<>();
//        Test sql function: test_get_reviews
        String result = (String) SupabaseAuthHelper.javaQueryDB("test_get_reviews").block();
        if (result != null) {
            JSONArray reviews = new JSONArray(result);

            for (int i = 0; i < reviews.length(); i++) {
                JSONObject reviewRow = reviews.getJSONObject(i);

                Review review = new Review(
                        reviewRow.getInt("id"),
                        reviewRow.getString("username"),
                        reviewRow.getInt("stars"),
                        reviewRow.getString("image"),
                        reviewRow.getString("text"),
                        0
                );

                reviewsList.add(review);
            }
        }
        return reviewsList;
    }

//    TODO derived value
    public void getReviewLikes() {}
}
