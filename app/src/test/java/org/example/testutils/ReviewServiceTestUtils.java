package org.example.testutils;

import org.example.models.Review;
import org.example.models.User;
import org.json.JSONObject;

public class ReviewServiceTestUtils {

    public static Review defaultReview() {
        return new Review.Builder()
                .numLikes(0)
                .build();
    }

    public static User defaultUser() {
        JSONObject userJson = new JSONObject();
        userJson.put("id", "testId");
        userJson.put("email", "testuser@test.com");
        userJson.put("username", "testUser");
        userJson.put("created_at", "2025-10-09T22:00:00Z");
        userJson.put("role", "user");

        return new User(userJson);
    }

    public static Review likedReview() {
        return new Review.Builder()
                .id(1)
                .likedByUser(true)
                .build();

    }

    public static Review unlikedReview() {
        return new Review.Builder()
                .id(2)
                .likedByUser(false)
                .build();

    }

    public static Review flaggedReview() {
        return new Review.Builder()
                .id(3)
                .flaggedByUser(true)
                .build();

    }

    public static Review unflaggedReview() {
        return new Review.Builder()
                .id(4)
                .flaggedByUser(false)
                .build();

    }


}
