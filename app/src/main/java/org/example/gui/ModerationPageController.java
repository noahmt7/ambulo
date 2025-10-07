package org.example.gui;

import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.services.ProfileService;

public class ModerationPageController extends ScreenControl {

    private final SystemManager sm = SystemManager.getInstance();

    public String getFxml() {
        return "/FXML/moderationpage.fxml";
    }

    public void init(Stage stage) {
        System.out.println("ModerationPageController init");
    }

    public void onDisplay() {}
}
