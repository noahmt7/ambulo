package org.example.services;

import org.example.SystemManager;
import org.example.models.Review;
import org.example.testutils.ReviewServiceTestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

public class ReviewServiceTest {
    private static ReviewService reviewService;

    @BeforeAll
    public static void setUp() {reviewService = new ReviewService(new SystemManager());}

    @Test
    public void testParseReviewsFromJson() {
        String json = "[{\"id\":7,\"username\":\"testuser\",\"stars\":3," +
                "\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\"," +
                "\"liked\":true,\"flagged\":false,\"hidden\":false}]";

        List<Review> reviews = reviewService.parseReviewsFromJson(json);
        Review review = reviews.getFirst();

        Assertions.assertEquals(1, reviews.size());
        Assertions.assertEquals(7, review.getId());
        Assertions.assertEquals("testuser", review.getUsername());
        Assertions.assertEquals(3, review.getStars());
        Assertions.assertEquals("testimage.jpg", review.getImageURL());
        Assertions.assertEquals("Some descriptive text", review.getText());
        Assertions.assertTrue(review.getLikedByUser());
        Assertions.assertFalse(review.getFlaggedByUser());
        Assertions.assertFalse(review.getHidden());
    }

    @Test
    public void testUpdateNumLikesIncrements() {
        Review review = ReviewServiceTestUtils.defaultReview();
        review.setNumLikes(0);
        review.setLikedByUser(false);

        reviewService.updateNumLikes(review);

        Assertions.assertEquals(1, review.getNumLikes());
    }

    @Test
    public void testUpdateNumLikesDecrements() {
        Review review = ReviewServiceTestUtils.defaultReview();
        review.setNumLikes(1);
        review.setLikedByUser(true);

        reviewService.updateNumLikes(review);

        Assertions.assertEquals(0, review.getNumLikes());
    }

}
