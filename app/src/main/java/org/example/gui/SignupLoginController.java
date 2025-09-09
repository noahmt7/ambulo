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
        return "/FXML/signupinpage.fxml";
    }


    /**
     * This init method is just defining all the button click events for this page
     **/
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

    /**
     * This method triggers when the user selects the Login button from the current window. This re-directs them to our
     * login page.
     **/
    @FXML
    public void onLogInClicked() {
        SystemManager.getNavigator().launchLoginPage();
    }


    /**
     * This method triggers when the user selects the Sign Up button from the current window. This re-directs them to our
     * signup page.
     **/
    @FXML
    public void onSignUpClicked() {
        SystemManager.getNavigator().launchSignupPage();
    }

    /**
     * This method triggers when the user selects the Home button from the nav bar. This re-directs them to our
     * landing page.
     **/
    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    /**
     * This method triggers when the user selects the view tracks button from the nav bar. This re-directs them to our
     * All Tracks page.
     **/
    @FXML
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }


}
