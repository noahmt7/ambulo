package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.SystemManager;

import java.awt.*;
import java.net.URI;
import java.util.HashMap;

public class LandingPageController extends ScreenControl {

    @FXML
    private Button prevReviewButton, nextReviewButton;

    @FXML
    private HBox review1Hbox, review2Hbox, review3Hbox, review4Hbox, review5Hbox;

    @FXML
    private Hyperlink teAraHyperlink, teKeteIpurangiHyperlink, kaHuruManuHyperlink;

    HashMap<Integer, HBox> hboxIndex = new  HashMap<>();
    int currentIndex = 0;

    @Override
    public String getFxml() {
        return "/FXML/landingpage.fxml";
    }

    /**
     * Initialises the hboxIndex Hashmap so that each number is assigned to a review Hbox component. Then only sets
     * one Hbox to visible (so that you can only see a single review at a time) and finally defines the button events.
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Initializing LandingPageController");
        hboxIndex.put(0, review1Hbox);
        hboxIndex.put(1, review2Hbox);
        hboxIndex.put(2, review3Hbox);
        hboxIndex.put(3, review4Hbox);
        hboxIndex.put(4, review5Hbox);

        review1Hbox.setVisible(true);

        prevReviewButton.setOnAction((e) -> prevReview());
        nextReviewButton.setOnAction((e) -> nextReview());

        teAraHyperlink.setOnAction((e) -> linkToWebpage("https://teara.govt.nz/"));
        teKeteIpurangiHyperlink.setOnAction((e) -> linkToWebpage("https://www.tki.org.nz/"));
        teKeteIpurangiHyperlink.setOnAction((e) -> linkToWebpage("https://www.tki.org.nz/"));
        kaHuruManuHyperlink.setOnAction((e) -> linkToWebpage("https://kahurumanu.co.nz/"));

    }

    @Override
    public void onDisplay() {
    }

    /**
     * Changes the review to the one previously seen. This method is called when the user clicks the left button on the
     * carousel.
     **/
    @FXML
    public void prevReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 4) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    /**
     * Changes the review to the one next seen. This method is called when the user clicks the right button on the
     * carousel.
     **/
    @FXML
    public void nextReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 1) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    /**
     * Given a URL String, Open in the User's Browser
     * @param link a web URL
     */
    public void linkToWebpage(String link) {
        try {
            Desktop.getDesktop().browse(new URI(link));
        } catch (Exception e) {
            System.out.println("Hyperlink Error");
            e.printStackTrace();
        }
    }
}
