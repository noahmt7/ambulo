package org.example.services;

import org.example.models.Review;
import org.example.testutils.ReviewServiceTestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;

import java.util.List;

public class ReviewServiceTest {
    private static ReviewService reviewService;

    @BeforeAll
    public static void setUp() {reviewService = new ReviewService();}

    @Test
    public void testCheckDurationEmptyFields() {
        // All valid inputs
        Assertions.assertNull(reviewService.checkDuration("0", "50"));
        Assertions.assertNull(reviewService.checkDuration("", "50"));
        Assertions.assertNull(reviewService.checkDuration("10", " "));
    }

    @Test
    public void testCheckDurationNonNumericFields() {
        // Invalid, non-numeric inputs
        Assertions.assertEquals("Hours and minutes must be integers", reviewService.checkDuration("Nan", "50"));
        Assertions.assertEquals("Hours and minutes must be integers", reviewService.checkDuration("Nan", "Blah"));
    }

    @Test
    public void testCheckDurationOutOfRange() {
        // Invalid, out of domain inputs
        String correctErrorMessage = "Hours must be between 0 and 140. Minutes between 0 and 59";
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("-1", ""));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("100000", "-25"));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("10", "87"));
    }

    @Test
    public void testParseReviewsFromJson() {
        String json = "[{\"id\":7,\"name\":\"Archer track\",\"username\":\"testuser\",\"stars\":3," +
                "\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\"," +
                "\"track\":1,\"liked\":true,\"flagged\":false,\"hidden\":false}]";

        List<Review> reviews = reviewService.parseReviewsFromJson(json);
        Review review = reviews.getFirst();

        Assertions.assertEquals(1, reviews.size());
        Assertions.assertEquals(7, review.getId());
        Assertions.assertEquals("Archer track", review.getTrackName());
        Assertions.assertEquals("testuser", review.getUsername());
        Assertions.assertEquals(3, review.getStars());
        Assertions.assertEquals("testimage.jpg", review.getImageURL());
        Assertions.assertEquals("Some descriptive text", review.getText());
        Assertions.assertEquals(1, review.getTrackId());
        Assertions.assertTrue(review.getLikedByUser());
        Assertions.assertFalse(review.getFlaggedByUser());
        Assertions.assertFalse(review.getHidden());
    }

    @Test
    public void testCheckDurationInvalid() {
        // Invalid, walk of 0 length
        Assertions.assertEquals("Walk must take at least 1 minute", reviewService.checkDuration("", ""));
    }

    @Test
    public void testCommentLengthTooLong() {
        // Valid
        String comment = "Curiosity drives progress, and progress depends on persistence. Every person who sets out to " +
                "learn something new eventually collides with confusion, doubt, and frustration. That struggle isn’t a " +
                "sign of weakness, but a sign that you are right at the edge of what you know, pressing into new ground. " +
                "Think of it as a boundary you are stretching outward, not a wall you can’t cross. Knowledge compounds " +
                "in the same way that savings do: small, consistent efforts accumulate into powerful returns. The key is" +
                " not perfection, but consistency, even when progress feels painfully slow. You don’t need massive leaps" +
                " each day—only the willingness to keep moving forward, even by inches. If you can sustain that, growth" +
                " becomes inevitable, and mastery simply a matter of time.";
        Assertions.assertEquals(comment.length(), 766);
        Assertions.assertNull(reviewService.checkComment(comment));
        String correctErrorMessage = "Invalid comment: Comment must be less than 800 characters";
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment(comment + "Now it's got to be over 800! In this case an error should be thrown!"));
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

    @Test
    public void testCommentLengthTooShort() {
        String correctErrorMessage = "Please enter at least 4 non-whitespace characters for your comment";
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment(""));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment("   ")); // 3 chars whitespace
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment("         ")); // > 4 chars whitespace
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment("  ad "));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment("the "));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment("   tab"));
    }

    @Test
    public void testImageUploadSizeValidation() {
        Path tongariro = null;
        try {
             tongariro = Path.of(
                    getClass().getClassLoader().getResource("TestImages/tongarirocircuit.jpg").toURI()
            );
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        reviewService.setImage(tongariro); // Image is 0.92MB
        Assertions.assertTrue(reviewService.underUploadSize());

        reviewService.resetSelectedImage();
        Path routeburn = null;
        try {
             routeburn = Path.of(
                    getClass().getClassLoader().getResource("TestImages/Routeburntest.jpg").toURI()
            );
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        reviewService.setImage(routeburn);
        Assertions.assertFalse(reviewService.underUploadSize()); // Image is 7.62MB
    }
}
