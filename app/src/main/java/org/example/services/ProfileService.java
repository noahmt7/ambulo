package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * This class is the service for profile related logic
 */
public class ProfileService {

    private final SystemManager systemManager;

    /**
     * Constructor creates new ProfileService with the given SystemManager
     * @param systemManager is used by this service
     */
    public ProfileService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    /**
     * Method to retrieve all reviews made by a user stored in the database,
     * and create a Review object with that information
     * @return Arraylist of all users reviews
     */
    public ArrayList<Review> getUserReviews() {

        String currentUserResult = (String) SupabaseAuthHelper.javaGetCurrentUser();
        JSONArray resArr = new JSONArray(currentUserResult);
        JSONObject userObj = resArr.getJSONObject(0);
        String sessionUsersId = userObj.getString("id");

        ArrayList<Review> reviewsList = new ArrayList<>();

        String result = (String) SupabaseAuthHelper.javaGetUserReviews(sessionUsersId);
        JSONArray reviews = new JSONArray(result);

        for (int i = 0; i < reviews.length(); i++) {
            JSONObject reviewRow = reviews.getJSONObject(i);

            int numLikes = getReviewLikes(reviewRow.getInt("id"));

            Review review = new Review(
                    reviewRow.getInt("id"),
                    reviewRow.getString("username"),
                    reviewRow.getInt("stars"),
                    reviewRow.getString("image"),
                    reviewRow.getString("text"),
                    numLikes
            );
            reviewsList.add(review);
        }
        return reviewsList;
    }

    /**
     * Method to calculate the integer value of how many likes a review has
     * @param review_id the given review id
     * @return an integer of how many likes the review has
     */
    public int getReviewLikes(int review_id) {
        return SupabaseAuthHelper.javaGetReviewLikes(review_id);
    }
}
