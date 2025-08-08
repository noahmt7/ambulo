package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class TrackPageController extends ScreenControl {
    @FXML
    private WebView mapWebView;

    @Override
    public String getFxml() {
        return "/FXML/trackpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Track Page!");
        String url = "https://maps.app.goo.gl/M7vTiKxzPKmwoETT8";
        mapWebView.getEngine().load(url);
    }

    @Override
    public void onDisplay() {

    }

}
