package org.example.testutils;

import org.example.models.Review;

import java.util.ArrayList;

public class ReviewServiceTestUtils {

    public static Review defaultReview() {
        ArrayList<ArrayList<String>> arr = new ArrayList<>();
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
