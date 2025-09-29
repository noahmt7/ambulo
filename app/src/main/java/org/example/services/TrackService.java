package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * This method uses the SupabaseAuthHelper class to query the "get_tracks" function in the database. Then the
     * function sets up a JSON array of this result  and iterates through this. Each track in the JSON array gets set
     * up to be a Track object and then the function then returns an array of these tracks.
     *
     * @return tracksList, an array of Track objects
     */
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
     * This method uses the SupabaseAuthHelper class to query the "get_tracks_with_name" function in the database.
     * Then the function sets up a JSON array of this result  and iterates through this. Each track in the JSON array
     * gets set up to be a Track object and then the function then returns an array of these tracks.
     *
     * @param name track name we are searching the database for
     * @return tracksList, an array of Track objects that contain this name (in either the track name or description)
     */
    public static ArrayList<Track> getTracksWithName(String name, List<String> selectedFilters) {
        ArrayList<Track> tracksList = new ArrayList<>();
        Map<String, Object> params = new HashMap<>();
        params.put("search_term", name);
        String result = (String) SupabaseAuthHelper.javaQueryDBTrackName("get_tracks_with_name", name, selectedFilters).block();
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
    }

    /**
     * Method to retrieve all reviews for a track stored in the database
     * Then sort into reviews that should be visible
     * @param track
     * @return Arraylist of all tracks reviews
     */
    public ArrayList<Review> getTrackReviews(Track track) {
        int trackId = track.getId();
        String sessionUsersId = systemManager.getUser().getId();
        String allReview = SupabaseAuthHelper.javaGetTrackReviews(trackId, sessionUsersId);

        ArrayList<Review> visibleReviews = new ArrayList<>();
        for (Review review : reviewService.parseReviewsFromJson(allReview)) {
            if (!review.getHidden()) {
                visibleReviews.add(review);
            }
        }
        return visibleReviews;
    }

    public static String getTrackImageUrl(String imageName) {
        return SupabaseBuckets.bucketGet(imageName);
    }
}