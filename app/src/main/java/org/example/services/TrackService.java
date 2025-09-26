package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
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

    private ArrayList<Track> returnedTracks;

    /**
     * Constructor for TrackService
     * @param systemManager Ambulo's SystemManager
     */
    public TrackService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public ArrayList<Track> getReturnedTracks() {
        return returnedTracks;
    }

    public void setReturnedTracks(ArrayList<Track> newTracks) {this.returnedTracks = newTracks;}

    /**
     * This method uses the SupabaseAuthHelper class to query the "get_tracks" function in the database. Then the
     * function sets up a JSON array of this result  and iterates through this. Each track in the JSON array gets set
     * up to be a Track object and then the function then returns an array of these tracks.
     *
     * @return tracksList, an array of Track objects
     */
    public void getAllTracks() {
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
        returnedTracks = tracksList;
    }

    /**
     * This method uses the SupabaseAuthHelper class to query the "get_tracks_with_name" function in the database.
     * Then the function sets up a JSON array of this result  and iterates through this. Each track in the JSON array
     * gets set up to be a Track object and then the function then returns an array of these tracks.
     *
     * @param name track name we are searching the database for
     * @return tracksList, an array of Track objects that contain this name (in either the track name or description)
     */
    public void getTracksWithName(String name, List<String> selectedFilters) {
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

        if (results == "") {
            results += "N/A";
        }

        return results;
    }
}
