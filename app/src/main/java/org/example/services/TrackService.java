package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.example.models.Track;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TrackService {
    private final SystemManager sm;

    private ArrayList<Track> returnedTracks;

    private Track currentTrack;

    /**
     * Constructor for TrackService
     */
    public TrackService() {
        this.sm = SystemManager.getInstance();
    }

    public ArrayList<Track> getReturnedTracks() {
        return returnedTracks;
    }

    public void setReturnedTracks(ArrayList<Track> newTracks) {this.returnedTracks = newTracks;}

    public void setCurrentTrack(Track currentTrack) {
        this.currentTrack = currentTrack;
    }

    public Track getCurrentTrack() {
        return currentTrack;
    }

    /**
     * This method uses the SupabaseAuthHelper class to query the "get_tracks" function in the database. Then the
     * function sets up a JSON array of this result  and iterates through this. Each track in the JSON array gets set
     * up to be a Track object and then the function then returns an array of these tracks.
     */
    public void getAllTracks() {
        String result = SupabaseAuthHelper.javaQueryDB("get_tracks");
        parseTracksFromJson(result);
    }

    /**
     * This method uses the SupabaseAuthHelper class to query the "get_tracks_with_name" function in the database.
     * Then the function sets up a JSON array of this result  and iterates through this. Each track in the JSON array
     * gets set up to be a Track object and then the function then returns an array of these tracks.
     *
     * @param name track name we are searching the database for
     */
    public void getTracksWithName(String name, List<String> selectedFilters) {
        String result = SupabaseAuthHelper.javaSearchTracks("get_tracks_with_name", name, selectedFilters).block();
        parseTracksFromJson(result);
    }

    /**
     * This method uses the SupabaseAuthHelper class to query the "search_by_species" function in the database.
     * Then the function sets up a JSON array of this result  and iterates through this. Each track in the JSON array
     * gets set up to be a Track object and then the function then returns an array of these tracks.
     *
     * @param species track name we are searching the database for
     */
    public void getTracksWithSpecies(String species, List<String> selectedFilters) {
        String result = SupabaseAuthHelper.javaSearchTracks("search_by_species", species, selectedFilters).block();
        parseTracksFromJson(result);
    }

    public void parseTracksFromJson(String result) {
        ArrayList<Track> tracksList = new ArrayList<>();
        JSONArray tracks = new JSONArray(result);

        for (int i = 0; i < tracks.length(); i++) {
            JSONObject trackRow = tracks.getJSONObject(i);

            int matches = 0;
            if (trackRow.has("num_matches")) {
                matches = trackRow.getInt("num_matches");
            }

            Track track = new Track(
                    trackRow.getInt("id"),
                    trackRow.getString("name"),
                    trackRow.getString("description"),
                    trackRow.getString("difficulty"),
                    trackRow.getInt("duration"),
                    trackRow.getDouble("longitude"),
                    trackRow.getDouble("latitude"),
                    trackRow.getString("image"),
                    matches
            );
            tracksList.add(track);
        }
        returnedTracks = tracksList;
    }

    /**
     * Formats the duration of the track
     * @return the duration of the track in day/hour/minute format
     */
    public String getFormattedDuration(Track track) {
        int days = track.getDuration() / (24 * 60);
        int remainingMinutes = track.getDuration() % (24 * 60);
        int hours = remainingMinutes / 60;
        int minutes = remainingMinutes % 60;

        String results = "";

        if (days > 0) {
            results += days + "d ";
        }
        if (hours > 0) {
            results += hours + "h ";
        }
        if (minutes > 0) {
            results += minutes + "m ";
        }

        if (results.isEmpty()) {
            results += "N/A";
        }

        return results;
    }

    public void setCurrentTrack(int trackId) {
        this.currentTrack = getTrackWithID(trackId);
    }

    public Track getTrackWithID(int trackId) {
        String result = SupabaseAuthHelper.javaQueryDBTrackID("get_tracks_with_id", trackId).block();
        parseTracksFromJson(result);
        return returnedTracks.get(0);
    }

    public String getMostLikedReviewImage(int trackId) {
        String result = SupabaseAuthHelper.javaGetMostLikedReviewImage(trackId);
        JSONArray jsonArray = new JSONArray(result);
        if (jsonArray.length() > 0) {
            JSONObject firstResult = jsonArray.getJSONObject(0);
            return firstResult.getString("image");
        }
        return "defaultReview.jpg";
    }
}