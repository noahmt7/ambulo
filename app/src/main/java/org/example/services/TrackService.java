package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class TrackService {
    private final SystemManager systemManager;

    public TrackService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public ArrayList<Track> getTrackReviews(Track track) {
        ArrayList<Track> reviewsList = new ArrayList<>();
        System.out.println(track.get)
//        Test sql function: test_get_reviews
        String result = (String) SupabaseAuthHelper.javaQueryDB("test_get_reviews").block();
//        if (result != null) {
//            JSONArray reviews = new JSONArray(result);
//
//            for (int i = 0; i < reviews.length(); i++) {
//                JSONObject reviewRow = reviews.getJSONObject(i);
//
//                Review review = new Review(
//                        reviewRow.getInt("id"),
//                        reviewRow.getString("username"),
//                        reviewRow.getInt("stars"),
//                        reviewRow.getString("image"),
//                        reviewRow.getString("text"),
//                        0
//                );
//
//                reviewsList.add(review);
//            }
//        }
        return reviewsList;
    }
}
