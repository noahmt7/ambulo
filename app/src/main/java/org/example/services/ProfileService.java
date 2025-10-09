package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Badge;
import org.example.models.Review;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * This class is the service for profile related logic
 */
public class ProfileService {

    private final SystemManager sm;
    private ArrayList<Review> userReviews;
    private ArrayList<Badge> userOwnedBadges;

    /**
     * Constructor creates new ReviewService with the given SystemManager
     */
    public ProfileService() {
        this.sm = SystemManager.getInstance();
    }

    /**
     * Method to retrieve all reviews made by a user stored in the database
     */
    public void storeUserReviews() {
        String sessionUsersId = sm.getUser().getId();

        String result = SupabaseAuthHelper.javaGetUserReviews(sessionUsersId);

        this.userReviews = sm.getReviewService().parseReviewsFromJson(result);
    }

    public ArrayList<Review> getUserReviews() {
        return this.userReviews;
    }

    /**
     * Method to retrieve the current users' username
     * @return String of the username
     */
    public String getUserName() {
        return sm.getUser().getUsername();
    }
    public ArrayList<Badge> getUserOwnedBadges() {return this.userOwnedBadges;}

    public void logOutUser() {
        SupabaseAuthHelper.javaLogOutCall();
    }

    /**
     * This method turns a JSONArray returned from the Kotlin Supabase call into an ArrayList of Badge objects. This
     * arrayList is then set to the userOwnedBadges class variable
     **/
    public void getUserBadges() {
        ArrayList<Badge> usersBadges = new ArrayList<>();
        String result = SupabaseAuthHelper.javaGetUserBadges(sm.getUser().getId());
        System.out.println("DB query: " + result);
        JSONArray badgesJSON = new JSONArray(result);

        for (int i = 0; i < badgesJSON.length(); i++) {
            JSONObject badge = badgesJSON.getJSONObject(i);
            int badgeId = badge.getInt("id");
            String badgeTitle = badge.getString("title");
            String badgeDescription = badge.getString("description");
            String imageName = badge.getString("image");
            Badge newBadge = new Badge(badgeId, badgeTitle, badgeDescription, imageName);
            usersBadges.add(newBadge);
        }
        System.out.println("User badges as Badge Objects: " + usersBadges);
        userOwnedBadges = usersBadges;
    }
}
