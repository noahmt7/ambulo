package org.example;

import org.example.gui.ScreenNavigator;

public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;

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
}
