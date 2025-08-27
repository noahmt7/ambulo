package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.example.SystemManager;
import javafx.scene.image.ImageView;


public class SignupLoginController extends ScreenControl {
    @FXML
    private Button homeButton, viewTracksButton;

    @FXML
    private Button loginButton, signupButton;

    @FXML
    private ImageView signupImage;

    @FXML
    private GridPane container;

    @Override
    public String getFxml() {
        return "/FXML/signupinpage2.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing SignupLoginController");

        //homeButton.setOnAction((e) -> onHomeClicked());
        //viewTracksButton.setOnAction((e) -> onViewTracksClicked());

        loginButton.setOnAction((e) -> onLogInClicked());
        signupButton.setOnAction((e) -> onSignUpClicked());
        signupImage.setPreserveRatio(true);
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(80);
        RowConstraints row = new RowConstraints();
        row.setPercentHeight(90);
        container.getColumnConstraints().add(column);
        container.getRowConstraints().add(row);
    }

    @Override
    public void onDisplay() {

    }

    @FXML
    public void onLogInClicked() {
        SystemManager.getNavigator().launchLoginPage();
    }

    @FXML
    public void onSignUpClicked() {
        SystemManager.getNavigator().launchSignupPage();
    }

    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    @FXML
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }


}
