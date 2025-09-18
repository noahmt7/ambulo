package org.example.testutils;

import org.example.models.Review;

public class ReviewServiceTestUtils {

    public static Review defaultReview() {
        String[] arr = new String[0];
        Review review = new Review(
                7,
                "testuser",
                3,
                "testimage.jpg",
                "Some descriptive text",
                0,
                false,
                false,
                false,
                0,
                arr
        );
        return review;
    }
}
