package org.example.testutils;

import org.example.models.Review;

import java.util.ArrayList;

public class ReviewServiceTestUtils {

    public static Review defaultReview() {
        ArrayList<ArrayList<String>> arr = new ArrayList<>();
        Review review = new Review.Builder()
                .numLikes(0)
                .build();
        return review;
    }
}
