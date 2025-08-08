package org.example.gui;

import javafx.stage.Stage;

public abstract class ScreenControl {

    public abstract String getFxml();

    public abstract void init(Stage stage);

    public abstract void onDisplay();
}
