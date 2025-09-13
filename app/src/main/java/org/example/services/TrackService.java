package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Track1;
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

    public ArrayList<Track1> getTracks() {
        ArrayList<Track1> tracksList = new ArrayList<>();
        String result = (String) SupabaseAuthHelper.javaQueryDB("get_tracks").block();
        if (result != null) {
            JSONArray tracks = new JSONArray(result);

            for (int i = 0; i < tracks.length(); i++) {
                JSONObject trackRow = tracks.getJSONObject(i);
                Track1 track = new Track1(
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
}
