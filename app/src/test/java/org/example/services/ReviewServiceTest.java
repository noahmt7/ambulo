package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.example.models.Sighting;
import org.example.models.Track;
import org.example.models.User;
import org.example.testutils.ReviewServiceTestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.URISyntaxException;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.mock;

public class ReviewServiceTest {
    private static ReviewService reviewService;

    @BeforeAll
    public static void setUp() {
        reviewService = new ReviewService();
    }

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
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("141", ""));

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

    @Test
    public void testAverageTrackRating() {
        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            // valid
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackRating(1))
                    .thenReturn("[{\"averagerating\":3}]");
            // null return
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackRating(2))
                    .thenReturn("[{\"averagerating\":null}]");

            String result = reviewService.getAverageTrackRating(1);
            Assertions.assertEquals("★★★☆☆", result);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaGetAverageTrackRating(1), Mockito.times(1));

            result = reviewService.getAverageTrackRating(2);
            Assertions.assertEquals("N/A", result);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaGetAverageTrackRating(2), Mockito.times(1));
        }
    }

    @Test
    public void testAverageTrackDuration() {
        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            // one day
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackDuration(1))
                    .thenReturn("[{\"averageduration\":1440}]");
            // one hour
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackDuration(2))
                    .thenReturn("[{\"averageduration\":60}]");
            // one minute
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackDuration(3))
                    .thenReturn("[{\"averageduration\":1}]");
            // no averare
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackDuration(4))
                    .thenReturn("[{\"averageduration\":0}]");
            // null return
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetAverageTrackDuration(5))
                    .thenReturn("[{\"averageduration\":null}]");

            String result = reviewService.getAverageTrackDuration(1);
            Assertions.assertEquals("1d ", result);

            result = reviewService.getAverageTrackDuration(2);
            Assertions.assertEquals("1h ", result);

            result = reviewService.getAverageTrackDuration(3);
            Assertions.assertEquals("1m ", result);

            result = reviewService.getAverageTrackDuration(4);
            Assertions.assertEquals("N/A", result);

            result = reviewService.getAverageTrackDuration(5);
            Assertions.assertEquals("N/A", result);

        }
    }

    @Test
    public void testGetTrackReviews() {
        Track testTrack = new Track(1, "testTrack", "", "", 1, 1.0, 1.0, "", 1);


        String testReviews = "[{\"id\":1,\"name\":\"Archer track\",\"username\":\"visible\",\"stars\":3,\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\",\"track\":1,\"liked\":true,\"flagged\":false,\"hidden\":false}," +
                "{\"id\":2,\"name\":\"Archer track\",\"username\":\"hidden\",\"stars\":3,\"image\":\"testimage.jpg\",\"text\":\"Some descriptive text\",\"track\":1,\"liked\":true,\"flagged\":false,\"hidden\":true}]";

        User testUser = ReviewServiceTestUtils.defaultUser();
        SystemManager mockedSystemManager = mock(SystemManager.class);
        Mockito.when(mockedSystemManager.getUser()).thenReturn(testUser);

        ReviewService testReviewService = new ReviewService(mockedSystemManager);

        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetTrackReviews(1, "testId"))
                    .thenReturn(testReviews);
            // return no sightings for either reviews
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetReviewSightings(1))
                    .thenReturn("[]");
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetReviewSightings(2))
                    .thenReturn("[]");

            testReviewService.getTrackReviews(testTrack);
            Assertions.assertEquals(1, testReviewService.getDisplayReviews().size());
            Assertions.assertEquals("visible", testReviewService.getDisplayReviews().getFirst().getUsername());
        }
    }

    @Test
    public void testGetReviewSightings() {
        String testSightings = "["
                + "{\"vernacular\":\"species1\",\"te_reo_translation\":\"translation1\"},"
                + "{\"vernacular\":\"species2\",\"te_reo_translation\":null}"
                + "]";

        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaGetReviewSightings(1))
                    .thenReturn(testSightings);

            ArrayList<Sighting> result = reviewService.getReviewSightings(1);
            Assertions.assertEquals(2, result.size());
            Assertions.assertEquals("species1", result.getFirst().getVernacularName());
            Assertions.assertEquals("species2", result.get(1).getVernacularName());
            Assertions.assertEquals("translation1", result.getFirst().getTeReoTranslation());
            Assertions.assertEquals("", result.get(1).getTeReoTranslation());
        }
    }

    @Test
    public void testUpdateDatabaseLikeStatus() {
        // mock system manager
        User testUser = ReviewServiceTestUtils.defaultUser();
        SystemManager mockedSystemManager = mock(SystemManager.class);
        Mockito.when(mockedSystemManager.getUser()).thenReturn(testUser);

        ReviewService testReviewService = new ReviewService(mockedSystemManager);


        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            // like
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaLikeReview(1, "testId"))
                    .thenAnswer(invocation -> null);

            // unlike
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaUnlikeReview(2, "testId"))
                    .thenAnswer(invocation -> null);


            Review likedReview = ReviewServiceTestUtils.likedReview();
            testReviewService.updateDatabaseLikeStatus(likedReview);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaUnlikeReview(1, "testId"));


            Review unlikedReview = ReviewServiceTestUtils.unlikedReview();
            testReviewService.updateDatabaseLikeStatus(unlikedReview);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaLikeReview(2, "testId"));

        }
    }

    @Test
    public void testToggleFlagStatus() {
        // mock system manager
        User testUser = ReviewServiceTestUtils.defaultUser();
        SystemManager mockedSystemManager = mock(SystemManager.class);
        Mockito.when(mockedSystemManager.getUser()).thenReturn(testUser);

        ReviewService testReviewService = new ReviewService(mockedSystemManager);

        Review flaggedReview = ReviewServiceTestUtils.flaggedReview();

        Review unflaggedReview = ReviewServiceTestUtils.unflaggedReview();

        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)) {
            // flag
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaFlagReview(4, "testId"))
                    .thenAnswer(invocation -> null);

            // unflag
            mockSupabaseAuthHelper.when(() -> SupabaseAuthHelper.javaUnflagReview(3, "testId"))
                    .thenAnswer(invocation -> null);


            testReviewService.toggleFlagStatus(flaggedReview);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaUnflagReview(3, "testId"));

            testReviewService.toggleFlagStatus(unflaggedReview);
            mockSupabaseAuthHelper.verify(() -> SupabaseAuthHelper.javaFlagReview(4, "testId"));

        }
    }



}

