package org.example.services;
import org.example.SystemManager;
import org.example.models.Review;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;


public class ReviewServiceTest {
    private static ReviewService reviewService;

    @BeforeAll
    public static void setUp() {
        reviewService = new ReviewService(new SystemManager());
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
        String correctErrorMessage = "Hours must be between 0 and 1000. Minutes between 0 and 59";
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("-1", ""));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("100000", "-25"));
        Assertions.assertEquals(correctErrorMessage, reviewService.checkDuration("10", "87"));
    }

    @Test
    public void testCheckDurationInvalid() {
        // Invalid, walk of 0 length
        Assertions.assertEquals("Walk must take at least 1 minute", reviewService.checkDuration("", ""));
    }

    @Test
    public void testCommentLengthTooLong() {
        // Valid
        String comment = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut " +
                "labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris\n";
        Assertions.assertEquals(comment.length(), 191);

        Assertions.assertNull(reviewService.checkComment(comment));
        String correctErrorMessage = "Invalid comment: Comment must be less than 200 characters";
        Assertions.assertEquals(correctErrorMessage, reviewService.checkComment(comment + "Now it's over 200!"));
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