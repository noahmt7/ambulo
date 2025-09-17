package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.example.models.User;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * This class is the service for profile related logic
 */
public class ProfileService {

    private final SystemManager systemManager;
    private final ReviewService reviewService;

    /**
     * Constructor creates new ReviewService with the given SystemManager
     * @param systemManager is used by this service
     */
    public ProfileService(SystemManager systemManager) {
        this.systemManager = systemManager;
        this.reviewService = systemManager.getReviewService();
    }

    /**
     * Method to retrieve all reviews made by a user stored in the database
     * @return Arraylist of all users reviews
     */
    public ArrayList<Review> getUserReviews() {
        String sessionUsersId = systemManager.getUser().getId();

        String result = SupabaseAuthHelper.javaGetUserReviews(sessionUsersId);

        return reviewService.parseReviewsFromJson(result);
    }

    /**
     * Method to retrieve the current users' username
     * @return String of the username
     */
    public String getUserName() {
        return systemManager.getUser().getUsername();
    }
}
