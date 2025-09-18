package org.example.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JavaScriptBridge {

    private static final Logger log = LogManager.getLogger(JavaScriptBridge.class);
    private TrackLocationInterface trackLocationInterface;

    /**
     * Constructs JavaScriptBridge
     * @param trackLocationLambda
     */
    public JavaScriptBridge(TrackLocationInterface trackLocationLambda) {
        trackLocationInterface = trackLocationLambda;
    }

    public JavaScriptBridge() {
        trackLocationInterface = (double lat, double lng) -> {};
    }

    /**
     * Sets the location coordiantes for the track map
     * @param lat the latitude for the track
     * @param lng the longitude for the track
     */
    public void setTrackLocation(double lat, double lng) {
        trackLocationInterface.setLocation(lat, lng);
    }

    /**
     * Interface for the track's location
     */
    public interface TrackLocationInterface {
        /**
         * sets the location of the track
         * @param lat latitude for the track
         * @param lng longitide for the track
         */
        void setLocation(double lat, double lng);
    }
}
