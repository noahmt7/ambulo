package org.example.testutils;

import org.example.models.Review;

public class ReviewServiceTestUtils {

    public static Review defaultReview() {
        return new Review.Builder()
                .numLikes(0)
                .build();
    }
}
