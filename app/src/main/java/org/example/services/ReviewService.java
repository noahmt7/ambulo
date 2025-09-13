package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;

import java.util.ArrayList;

public class ReviewService {

    private final SystemManager systemManager;

    /**
     * Constructor for ReviewService
     * @param systemManager Ambulo's SystemManager
     */
    public ReviewService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public boolean checkDuration(String hours, String minutes) {
        int hour;
        int minute;

        if (hours.isEmpty()) {
            hour = 0;
        }
        if (minutes.isEmpty()) {
            minute = 0;
        }


        try {
            hour = Integer.parseInt(hours);
            minute = Integer.parseInt(minutes);
        } catch (NumberFormatException e) {
            System.out.println("Invalid hours or minutes");
            return false;
        }

        if (hour < 0 || minute < 0 || hour > 1000 || minute > 1000) {
            System.out.println("Invalid hours or minutes");
        }

        return true;
    }


    public boolean checkComment(String comment) {
        if (comment.isEmpty()) {
            System.out.println("Please enter something for the review comment");
            return false;
        }
        if (comment.length() > 1000) {
            System.out.println("Invalid comment: Comment is too long");
            return false;
        }
        return true;
    }

    public void writeReviewtoDatabase(Review reviews, int trackId) {
        SupabaseAuthHelper.javainsertReviewDB(reviews, trackId);
    }

}
