package org.example;

import org.example.gui.ScreenNavigator;
import org.example.models.Track;

public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;

    private static Track selectedTrack;

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        navigator.launchLandingPage();
    }

    public static SystemManager getInstance() {
        return managerInstance;
    }

    public static ScreenNavigator getNavigator() {
        return navigator;
    }

    public static Track getSelectedTrack() { return selectedTrack; }

    public static void setSelectedTrack(Track newSelectedTrack) { selectedTrack = newSelectedTrack; }
}
