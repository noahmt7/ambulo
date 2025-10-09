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

    public static Review hiddenReview() {
        return new Review.Builder()
                .isHidden(true)
                .build();

    }

    public static Review visibleReview() {
        return new Review.Builder()
                .isHidden(false)
                .build();

    }
}
