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

    /**
     * Constructor for TrackService
     * @param systemManager Ambulo's SystemManager
     */
    public TrackService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public ArrayList<Track> getTracks() {
        ArrayList<Track> tracksList = new ArrayList<>();
        String result = (String) SupabaseAuthHelper.javaQueryDB("get_tracks").block();
        if (result != null) {
            JSONArray tracks = new JSONArray(result);

            for (int i = 0; i < tracks.length(); i++) {
                JSONObject trackRow = tracks.getJSONObject(i);
                Track track = new Track(
                        trackRow.getInt("id"),
                        trackRow.getString("name"),
                        trackRow.getString("description"),
                        trackRow.getString("difficulty"),
                        trackRow.getInt("duration"),
                        trackRow.getDouble("longitude"),
                        trackRow.getDouble("latitude"),
                        trackRow.getString("image")
                );
                tracksList.add(track);
            }
        }
        return tracksList;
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
