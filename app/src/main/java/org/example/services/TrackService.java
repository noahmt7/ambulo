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
    private final ReviewService reviewService;

    /**
     * Constructor for TrackService
     * @param systemManager Ambulo's SystemManager
     */
    public TrackService(SystemManager systemManager) {
        this.systemManager = systemManager;
        this.reviewService = systemManager.getReviewService();
    }

    public ArrayList<Track> getTracks() {
        ArrayList<Track> tracksList = new ArrayList<>();
        String result = SupabaseAuthHelper.javaQueryDB("get_tracks");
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
        return tracksList;
    }

    /**
     * Method to retrieve all reviews for a track stored in the database
     * @param track
     * @return Arraylist of all tracks reviews
     */
    public ArrayList<Review> getTrackReviews(Track track) {

        int trackId = track.getId();
        String result = SupabaseAuthHelper.javaGetTrackReviews(trackId);

        return reviewService.parseReviewsFromJson(result);
    }
}
