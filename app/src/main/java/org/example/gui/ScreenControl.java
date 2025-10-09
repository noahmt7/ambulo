package org.example.gui;

import javafx.scene.Group;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.example.models.Sighting;

import java.util.ArrayList;
import java.util.Objects;

import static java.lang.Integer.min;

/**
 * This class is used for defining the shared structure of all controller classes in our application
 **/
public abstract class ScreenControl {

    /**
     * This method is used in controllers for defining the filepath to their respective FXML file
     * @return A string with the file path of the FXML file
     **/
    public abstract String getFxml();

    /**
     * A initialisation method which is called when loading a new FXML controller in the screenNavigator class
     **/
    public abstract void init(Stage stage);

    //TODO: Write JavaDoc here once I understand its use
    public abstract void onDisplay();


    /**
     * Creates a single review card by calling helper methods
     * @param review the Review the new Review card is of
     * @param color the background color of the text component
     * @param hasMenu weather this Review Card needs a menu or not
     * @param controller The controller where the review is being displayed (there is some unique behaviour depending on
     *                   this controller class)
     * @return the created Review Card object
     */
    protected VBox createReviewCard(Review review, String color, Boolean hasMenu, ScreenControl controller) {
        VBox reviewCard = new VBox();
        reviewCard.getStyleClass().add("review-card");
        VBox.setVgrow(reviewCard, Priority.ALWAYS);
        HBox reviewCardImage = createReviewCardImage(review);
        VBox reviewCardTextpane = createReviewCardTextpane(review, hasMenu, controller, color);
        HBox reviewCardContent = createReviewCardContent(color);
        reviewCardContent.getChildren().addAll(reviewCardImage, reviewCardTextpane);
        reviewCard.getChildren().add(reviewCardContent);
        return reviewCard;
    }

    /**
     * Helper function of {@link #createReviewCard(Review, String, Boolean, ScreenControl)}
     * Adds a button behind each review so that they are able to be clicked onto. This button is either a button to
     * go to that track (the one which the review was left on), invisible (in the case of the featured reviews on the
     * landing page) or a more button so that users can see further details on a single review
     * @param controller the controller in which the review card is displayed
     * @param review the Review being displayed in the review card
     * @param color the background color of review
     * @return the button behind the review card
     */
    private Button createReviewButton(ScreenControl controller, Review review, String color) {
        Button addReviewButton = new Button();
        if (controller instanceof ProfileController) {
            addReviewButton.setText("View Track");
        } else if (controller instanceof LandingPageController) {

        } else {
            addReviewButton.setText("More...");
        }
        addReviewButton.getStyleClass().add("review-button");
        addReviewButton.setOnAction(event -> {
            if (controller instanceof TrackPageController track) {
                VBox newReviewPopUp = createExtendedReview(review, color, controller);
                newReviewPopUp.idProperty().set("extendedReview");
                track.reviewClicked(newReviewPopUp);
            } else if (controller instanceof ModerationPageController moderation) {
                VBox newReviewPopUp = createExtendedReview(review, color, controller);
                newReviewPopUp.idProperty().set("extendedReview");
                moderation.reviewClicked(newReviewPopUp);
            } else {
                SystemManager sm = SystemManager.getInstance();
                if (SystemManager.getSignedIn()) {
                    int trackId = review.getTrackId();
                    sm.getTrackService().setCurrentTrack(trackId);
                    SystemManager.getNavigator().launchTrackPage();
                } else {
                    SystemManager.getNavigator().launchSignupLoginPage();
                }
            }
        });
        return addReviewButton;
    }

    /**
     * Helper function of {@link #createReviewCard(Review, String, Boolean, ScreenControl)}
     * Creates the Hbox that stores all the Content of the Review card
     * @param color the background color of the content HBox
     * @return an HBox which will contain all the content of the Review Card
     */
    private HBox createReviewCardContent(String color) {
        HBox reviewCardContent = new HBox();
        reviewCardContent.getStyleClass().add("review-card__content");
        reviewCardContent.setStyle("-fx-background-color: " + color + ";");
        HBox.setHgrow(reviewCardContent, Priority.ALWAYS);
        return reviewCardContent;
    }

    /**
     * Helper function of {@link #createReviewCard(Review, String, Boolean, ScreenControl)}
     * Creates the image of the Review Card, utilising groups, imageViews and the correctImageRotation() static class
     * to ensure that the image in the review is up-right (and respects the image ratios) when displayed
     * @param review the Review the new Review card is of
     * @return an HBox with the correct background imag
     */
    private HBox createReviewCardImage(Review review) {
        HBox reviewCardImageHbox = new HBox();
        ImageView reviewCardImage = new ImageView();
        reviewCardImage.setPreserveRatio(true);
        reviewCardImageHbox.getChildren().add(reviewCardImage);

        reviewCardImageHbox.getStyleClass().add("review-card__content__image");
        // Wrap the ImageView in a Group so rotation won't break layout
        Group imageGroup = new Group(reviewCardImage);
        reviewCardImageHbox.getChildren().add(imageGroup);

        String reviewImageURL = review.getImageURL();


        SupabaseBuckets.correctImageRotation(reviewImageURL, reviewCardImage, false);

        return reviewCardImageHbox;
    }

    /**
     * Helper function of {@link #createReviewCard(Review, String, Boolean, ScreenControl)}
     * Creates the Review Card "textpane" a VBox which stores the text components of the review Card
     * @param review the Review the new Review card is of
     * @return a VBox with all the text content of the Review Card
     */
    private VBox createReviewCardTextpane(Review review, Boolean hasMenu, ScreenControl controller, String color) {
        // main VBox
        VBox reviewCardTextpane = new VBox();
        HBox.setHgrow(reviewCardTextpane, Priority.ALWAYS);
        VBox.setVgrow(reviewCardTextpane, Priority.ALWAYS);
        reviewCardTextpane.getStyleClass().add("review-card__content__textpane");

        // add key information
        Label username = new Label("@" + review.getUsername());
        Label trackName = new Label(review.getTrackName());
        int MAX_STARS = 5;
        String stars = "★".repeat(review.getStars()) + "☆".repeat(MAX_STARS - review.getStars());
        Label rating = new Label(stars);

        // Main Review Content
        Text reviewCardTextpaneText = new Text(review.getText());
        reviewCardTextpaneText.setWrappingWidth(700);

        // Vbox which holds the main Text
        VBox reviewCardTextpaneTextContainer = new VBox();
        VBox.setVgrow(reviewCardTextpaneTextContainer, Priority.ALWAYS);
        reviewCardTextpaneTextContainer.getStyleClass().add("review-card__content__textpane__text");
        reviewCardTextpaneTextContainer.getChildren().add(reviewCardTextpaneText);

        // Scroll Pane which stores the reviewCardTextpaneTextContainer
        ScrollPane reviewCardTextpaneScrollPane = createReviewCardTextScrollPane();
        reviewCardTextpaneScrollPane.setContent(reviewCardTextpaneTextContainer);

        VBox sightings = new VBox();
        if (!review.getTags().isEmpty()) {
            ArrayList<Sighting> tags = review.getTags();
            boolean extended = false;
            sightings = addSightings(tags, extended);
        }

        if (hasMenu) {
            HBox reviewCardMenu = createReviewCardMenu(review, controller, color, false);
            reviewCardTextpane.getChildren().addAll(username, rating, reviewCardTextpaneScrollPane, sightings, reviewCardMenu);
        } else {
            HBox innerModerationHBox = new HBox();
            Button trackLinkButton = createReviewButton(controller, review, color);
            if (controller instanceof ModerationPageController) {
                Label flagCountLabel = new Label("Number of Flags: " + review.getNumFlags());
                flagCountLabel.getStyleClass().add("flag-count-label");
                HBox reviewEvaluation = createReviewEvaluation(review, reviewCardTextpane);
                Region region = new Region();
                HBox.setHgrow(region, Priority.ALWAYS);
                innerModerationHBox.getChildren().addAll(trackLinkButton, region, flagCountLabel, reviewEvaluation);
                reviewCardTextpane.getChildren().addAll(trackName, rating, reviewCardTextpaneScrollPane, sightings, innerModerationHBox);

            } else {
//                Profile page
                HBox likes = setLikes(review);
                HBox innerProfileHBox = new HBox();
                Region region = new Region();
                HBox.setHgrow(region, Priority.ALWAYS);
                innerProfileHBox.getChildren().addAll(trackLinkButton, region, likes);
                reviewCardTextpane.getChildren().addAll(trackName, rating, reviewCardTextpaneScrollPane, sightings, innerProfileHBox);
            }

        }

        return reviewCardTextpane;
    }

    /**
     * Helper function of {@link #createReviewCardTextpane(Review, Boolean, ScreenControl, String)}
     * Method sets up the numlikes and like button for a review in profile page
     * @param review the given review
     * @return HBox which includes like label and button
     */
    private HBox setLikes(Review review) {
        HBox likesHBox = new HBox();
        Label numLikesLabel = new Label("" + review.getNumLikes());
        Button likeButton = createLikeButton(review, numLikesLabel);
        likesHBox.getChildren().addAll(likeButton, numLikesLabel);
        return likesHBox;
    }

    /**
     * Helper function of {@link #createReviewCardTextpane(Review, Boolean, ScreenControl, String)}
     * Method sets up number of flags label and accept/remove buttons for moderation page
     * @param review the given review
     * @param reviewCardTextpane the review card
     * @return HBox containing label and buttons
     */
    private HBox createReviewEvaluation(Review review, VBox reviewCardTextpane) {
        HBox reviewEvaluation = new HBox();
        Button removeButton = new Button("Remove");
        Button acceptButton = new Button("Accept");

        removeButton.getStyleClass().add("review-button");
        acceptButton.getStyleClass().add("review-button");

        reviewEvaluation.setSpacing(10);

        reviewEvaluation.getChildren().addAll(removeButton, acceptButton);
        setEvaluationButtonOnActions(review, removeButton, acceptButton, reviewCardTextpane);
        return reviewEvaluation;
    }

    /**
     * Helper function of {@link #createReviewEvaluation(Review, VBox)}
     * Method creates onActions for the remove and accept buttons on moderation page
     * Also gets the root review card VBox to pass through to {@link #evaluationButtonClicked(VBox)}
     * @param review the given review
     * @param removeButton the remove button
     * @param acceptButton the accept button
     * @param reviewCardTextpane the review card
     */
    private void setEvaluationButtonOnActions(Review review, Button removeButton, Button acceptButton, VBox reviewCardTextpane) {
        removeButton.setOnAction((event) -> {
            SupabaseAuthHelper.javaDeleteReview(review.getId());
            evaluationButtonClicked(reviewCardTextpane);
        });
        acceptButton.setOnAction((event) -> {
            SupabaseAuthHelper.javaDeleteAllFlagsForReview(review.getId());
            evaluationButtonClicked(reviewCardTextpane);

        });
    }

    /**
     * Helper function of {@link #setEvaluationButtonOnActions(Review, Button, Button, VBox)}
     * Method sets review card as disabled and decreases opacity when the accept or remove button has been clicked for a review on the moderation page
     * @param reviewCardTextpane the textpane of the review card to be disabled and opacity to decrease
     */
    private void evaluationButtonClicked(VBox reviewCardTextpane) {
        HBox outer = (HBox) reviewCardTextpane.getParent();
        VBox reviewCard = (VBox) outer.getParent();
        reviewCard.setOpacity(0.5);
        reviewCard.setDisable(true);
    }

    /**
     * Helper function of {@link #createReviewCardTextpane(Review, Boolean, ScreenControl, String)}
     * Creates a Scroll Pane where the Main Body of the Review Text is Stored
     * @return a ScrollPane to put the main review text in
     */
    private ScrollPane createReviewCardTextScrollPane() {
        ScrollPane reviewCardTextpaneScrollPane = new ScrollPane();
        reviewCardTextpaneScrollPane.setFitToHeight(false);
        reviewCardTextpaneScrollPane.setFitToWidth(true);
        reviewCardTextpaneScrollPane.setPannable(true);
        // disable the sidebars
        reviewCardTextpaneScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        reviewCardTextpaneScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return reviewCardTextpaneScrollPane;
    }

    /**
     * Helper function of  {@link #createReviewCardTextpane(Review, Boolean, ScreenControl, String)}
     * Adds sightings (with both vernacular and maori names , if applicable) into a VBox to be added to the review.
     * It adds a max of 2 tags - if the user has more, it also adds a "More..." tag.
     * @param tags - all the tags a user selected
     * @param extended If true, all sightings are displayed. This is used in the extended review view
     * @return a VBox containing all the sighting tag objects
     */
    private VBox addSightings(ArrayList<Sighting> tags, boolean extended) {
        VBox container = new VBox();
        VBox.setVgrow(container, Priority.ALWAYS);
        FlowPane sightings = new FlowPane();
        sightings.getStyleClass().add("review-card__sightings");
        int max = tags.size();
        if (!extended) {
            max = 2;
        }
        for (int i = 0; i < min(tags.size(), max); i += 1) {
            String english = tags.get(i).getVernacularName();
            String maori = tags.get(i).getTeReoTranslation();
            sightings = individualSightingAdd(english, maori, sightings);
        }
        if (tags.size() > 3 && !extended) {
            sightings = addExtraSighting(sightings);
        }
        container.getChildren().add(sightings);
        return container;
    }

    /**
     * A helper function of {@link #addSightings(ArrayList, boolean)} in charge of adding individual
     * sightings to the FlowPane.
     *
     * @param english, the English name for a given sighting.
     * @param maori, the Māori name for a given sighting.
     * @param sightings, the overall FlowPane of sighting tags.
     *
     * @return sightings, the updated FlowPane containing the new sighting.
     */
    private FlowPane individualSightingAdd(String english, String maori, FlowPane sightings) {
        HBox tagBox = new HBox();
        Label tagLabel;
        if (!Objects.equals(maori, "")) {
            tagLabel = new Label(english + " | " + maori);
        } else {
            tagLabel = new Label(english);
        }
        tagBox.getChildren().add(tagLabel);
        tagBox.getStyleClass().add("review-card__sighting");
        tagLabel.getStyleClass().add("review-card__sightings_label");
        sightings.getChildren().add(tagBox);
        return sightings;
    }

    /**
     * A helper function of {@link #addSightings(ArrayList, boolean)} in charge of adding the extra "More..."
     * tag if the user has over 3 tags chosen.
     * @param sightings, the overall FlowPane of tagged sightings.
     * @return sightings, the updated FlowPane containing sightings.
     */
    private FlowPane addExtraSighting(FlowPane sightings) {
        HBox moreBox = new HBox();
        Label moreLabel = new Label("...");
        moreBox.getStyleClass().add("review-card__sighting");
        moreLabel.getStyleClass().add("review-card__sightings_label");
        moreBox.getChildren().add(moreLabel);
        sightings.getChildren().add(moreBox);
        return sightings;
    }

    /**
     * Helper function of {@link #createReviewCardTextpane(Review, Boolean, ScreenControl, String)}
     * If a menu is needed, create one
     * The consists of a Like button, A Label showing the number of likes, and a Flag Button
     *
     * @param review the Review the new Review card is of
     * @param controller the controller in which the review will be displayed
     * @param color the color of the review card
     * @param extended TODO: Figure out what this param does!
     */
    private HBox createReviewCardMenu(Review review, ScreenControl controller, String color, Boolean extended) {
        HBox reviewCardMenu = new HBox();
        HBox.setHgrow(reviewCardMenu, Priority.ALWAYS);
        reviewCardMenu.getStyleClass().add("review-card__menu");

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Label numLikesLabel = new Label("" + review.getNumLikes());
        Button likeButton = createLikeButton(review, numLikesLabel);
        Button flagButton = createFlagButton(review);

        if (!extended && !(controller instanceof LandingPageController)) {
            Button extendedReviewButton = createReviewButton(controller, review, color);
            reviewCardMenu.getChildren().addAll(extendedReviewButton, space, likeButton, numLikesLabel, flagButton);
        } else {
            reviewCardMenu.getChildren().addAll(space, likeButton, numLikesLabel, flagButton);
        }
        return reviewCardMenu;
    }

    /**
     * Helper function of {@link #createReviewCardMenu(Review, ScreenControl, String, Boolean)}.
     * Method creates like button and sets icon to reflect previous interactions
     * Sets event for when like button is clicked
     *
     * @param review the relevant Review object
     * @param numLikesLabel the relevant label for displaying the reviews current amount of likes
     *
     * @return setup likeButton
     */
    private Button createLikeButton(Review review, Label numLikesLabel) {
        Button likeButton = new Button("");

        likeButton.setOnMouseClicked(event -> {onLikeButtonClicked(review, likeButton, numLikesLabel);});
        if (review.getLikedByUser()) {
            likeButton.getStyleClass().add("review-card__menu__like-button--filled");
        } else {
            likeButton.getStyleClass().add("review-card__menu__like-button--outlined");
        }
        return likeButton;
    }

    /**
     * Helper function of {@link #createReviewCardMenu(Review, ScreenControl, String, Boolean)}
     * Method creates flag button and sets icon to reflect previous interactions
     * Sets event for when flag button is clicked
     * @param review the relevant Review object
     * @return setup flagButton
     */
    private Button createFlagButton(Review review) {
        Button flagButton = new Button("");
        flagButton.setOnMouseClicked(event -> {onFlagButtonClicked(review, flagButton);});

        if (review.getFlaggedByUser()) {
            flagButton.getStyleClass().add("review-card__menu__flag-button--filled");
        } else {
            flagButton.getStyleClass().add("review-card__menu__flag-button--outlined");
        }
        return flagButton;
    }

    /**
     * Method that is called when a review's Like button is clicked. It updates the variables keeping track of the like
     * status of that review. If the user is not signed in, they are directed to the signup page (this is used for when
     * a user tries to like a review on the landing page carousel)
     *
     * @param review the review that was liked
     * @param likeButton the Button which has been clicked
     * @param numLikesLabel the label which displays the number of likes for that review
     */
    private void onLikeButtonClicked(Review review, Button likeButton, Label numLikesLabel) {
        if (SystemManager.getSignedIn()) {
            SystemManager.getInstance().getReviewService().toggleLikeStatus(review);
            updateLikeButton(review, likeButton);
            review.setLikedByUser(!review.getLikedByUser());
            numLikesLabel.setText("" + review.getNumLikes());
        } else {
            SystemManager.getNavigator().launchSignupLoginPage();
        }

    }

    /**
     * Method sets what the like button icon should look like after it has been clicked
     * @param review the review that was liked
     * @param likeButton the like button that was clicked
     */
    private void updateLikeButton(Review review, Button likeButton) {
        if (review.getLikedByUser()) {
            likeButton.getStyleClass().remove("review-card__menu__like-button--filled");
            likeButton.getStyleClass().add("review-card__menu__like-button--outlined");
        } else {
            likeButton.getStyleClass().remove("review-card__menu__like-button--outlined");
            likeButton.getStyleClass().add("review-card__menu__like-button--filled");
        }
    }

    /**
     * Method that is called when a review's Flag button is clicked. Once again we check that the user is logged in
     * before we allow the flagging to be done
     *
     * @param review the review that was flagged
     * @param flagButton the button which was clicked to flag the review
     */
    private void onFlagButtonClicked(Review review, Button flagButton) {
        if (SystemManager.getSignedIn()) {
            SystemManager.getInstance().getReviewService().toggleFlagStatus(review);
            updateFlagButton(review, flagButton);
            review.setFlaggedByUser(!review.getFlaggedByUser());
        } else {
            SystemManager.getNavigator().launchSignupLoginPage();
        }
    }

    /**
     * Method sets what the flag button icon should look like after it has been clicked
     * @param review the review that was flagged
     * @param flagButton the flag button that was clicked
     */
    private void updateFlagButton(Review review, Button flagButton) {
        if (review.getFlaggedByUser()) {
            flagButton.getStyleClass().remove("review-card__menu__flag-button--filled");
            flagButton.getStyleClass().add("review-card__menu__flag-button--outlined");
        } else {
            flagButton.getStyleClass().remove("review-card__menu__flag-button--outlined");
            flagButton.getStyleClass().add("review-card__menu__flag-button--filled");
        }
    }

    /**
     * Function which creates an extended review VBox to be displayed on the track page.
     * @param review the current review being extended
     * @param colour the background colour of the review card
     * @return A VBox of the extended review
     */
    public VBox createExtendedReview(Review review, String colour, ScreenControl controller) {
        VBox reviewCard = new VBox();
        reviewCard.getStylesheets().add(getClass().getResource("/Styles/track_page.css").toExternalForm());
        reviewCard.getStyleClass().add("extended-review-card__overall-card-vbox");
        ScrollPane reviewScrollPane = createExtReviewScrollPane();
        reviewCard.getChildren().add(reviewScrollPane);

        VBox overallReviewVbox = createExtReviewOverallVBox(colour);
        reviewScrollPane.setContent(overallReviewVbox);
        reviewScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        HBox reviewHBox = new HBox();
        overallReviewVbox.getChildren().add(reviewHBox);
        if (controller instanceof TrackPageController) {
            HBox menu = createReviewCardMenu(review, controller, colour, true);
            VBox.setMargin(menu, new Insets(30, 30, 30, 30));
            Region spaceVertical = new Region();
            VBox.setVgrow(spaceVertical, Priority.ALWAYS);
            overallReviewVbox.getChildren().addAll(spaceVertical, menu);
        }

        reviewHBox.setFillHeight(true);
        reviewHBox.setMaxWidth(Double.MAX_VALUE);
        VBox reviewImageBox = createExtReviewCardImageBox(review);
        reviewImageBox.setMaxWidth(Double.MAX_VALUE);
        VBox sightings = createExtReviewSightings(review);
        reviewImageBox.getChildren().add(sightings);

        VBox reviewContentBox = extendedTextVbox(review);
        reviewContentBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setMargin(reviewContentBox, new Insets(30, 30, 0, 30));
        Button exitButton = createExtReviewExitButton(reviewCard, controller);
        Region spaceHorizontal = new Region();
        HBox.setHgrow(spaceHorizontal, Priority.ALWAYS);
        reviewHBox.getChildren().addAll(reviewImageBox, reviewContentBox, spaceHorizontal, exitButton);
        return reviewCard;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     * Creates the extended text VBox and populates it with relevant information and entire review text
     * @param review The review currently being displayed
     */
    private VBox extendedTextVbox(Review review) {
        VBox reviewTextSection = new VBox();
        Label username = new Label("@" + review.getUsername());
        username.getStyleClass().add("extended-review-card__label");
        int MAX_STARS = 5;
        String stars = "★".repeat(review.getStars()) + "☆".repeat(MAX_STARS - review.getStars());
        Label rating = new Label(stars);
        rating.getStyleClass().add("extended-review-card__label");

        reviewTextSection.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(reviewTextSection, Priority.ALWAYS);
        // Main Review Content
        Text reviewCardTextpaneText = new Text(review.getText());
        reviewCardTextpaneText.setWrappingWidth(700);

        // Vbox which holds the main Text
        VBox reviewCardTextpaneTextContainer = new VBox();
        VBox.setVgrow(reviewCardTextpaneTextContainer, Priority.ALWAYS);
        reviewCardTextpaneTextContainer.getStyleClass().add("extended-review-card__text");
        reviewCardTextpaneTextContainer.getStyleClass().add("review-card__content__textpane__text");

        reviewCardTextpaneText.wrappingWidthProperty().bind(
                reviewTextSection.widthProperty().subtract(20)
        );

        reviewCardTextpaneTextContainer.getChildren().add(reviewCardTextpaneText);

        reviewTextSection.getChildren().add(username);
        reviewTextSection.getChildren().add(rating);
        reviewTextSection.getChildren().add(reviewCardTextpaneTextContainer);
        return reviewTextSection;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     *
     * @return a ScrollPane for the extended review and returns this
     */
    private ScrollPane createExtReviewScrollPane() {
        ScrollPane newScrollPane = new ScrollPane();
        VBox.setVgrow(newScrollPane, Priority.ALWAYS);
        VBox.setMargin(newScrollPane, new Insets(100, 100, 100, 100));
        newScrollPane.getStyleClass().add("extended-review-card__scroll");
        newScrollPane.setFitToHeight(true);
        newScrollPane.setFitToWidth(true);
        return newScrollPane;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     * Creates the overall extended review VBox and sets the colour to match the original review card colour
     * @param colour The background colour for the review
     */
    private VBox createExtReviewOverallVBox(String colour) {
        VBox newOverallVBox = new VBox();
        newOverallVBox.setStyle("-fx-background-color: "+ colour +";");
        VBox.setVgrow(newOverallVBox, Priority.ALWAYS);
        HBox.setHgrow(newOverallVBox, Priority.ALWAYS);
        newOverallVBox.setFillWidth(true);
        return newOverallVBox;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     * Creates the review image box and returns a VBox including this image
     * @param review The review currently being displayed
     */
    private VBox createExtReviewCardImageBox(Review review) {
        VBox reviewImageBox = new VBox();
        HBox reviewCardImage = new HBox();
        reviewCardImage.getStyleClass().add("extended-review-card__content__image");

        ImageView extendReviewImageView = new ImageView();
        extendReviewImageView.setPreserveRatio(true);

        Group extendReviewGroup = new Group(extendReviewImageView);
        reviewCardImage.getChildren().add(extendReviewGroup);

        SupabaseBuckets.correctImageRotation(review.getImageURL(), extendReviewImageView, true);

        reviewImageBox.getChildren().add(reviewCardImage);
        HBox.setMargin(reviewImageBox, new Insets(30, 0, 0, 30));
        return reviewImageBox;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     * Creates the sightings for the current review and returns a VBox with these sightings incuded
     * @param review The review currently being displayed
     */
    private VBox createExtReviewSightings(Review review) {
        VBox sightings = new VBox();
        if (!review.getTags().isEmpty()) {
            ArrayList<Sighting> tags = review.getTags();
            sightings = addSightings(tags, true);
        }
        return sightings;
    }

    /**
     * Helper function of {@link #createExtendedReview(Review, String, ScreenControl))}
     * Creates the exit button displayed in the top right corner of the extended review
     */
    private Button createExtReviewExitButton(VBox review, ScreenControl controller) {
        Button exitButton = new Button("X");
        exitButton.setOnAction(e -> {exitReview(review, controller);});
        exitButton.getStyleClass().add("extended-review-card__content__exit-button");
        HBox.setMargin(exitButton, new Insets(30, 30, 0, 0));
        return exitButton;
    }

    /**
     * Helper function of {@link #createExtReviewExitButton(VBox, ScreenControl)}
     * Calls the TrackPageController function which removes the extended review from being displayed
     * @param review the extended review vBox to be closed
     * @param controller to determine where the exit review call is coming from (moderationPageController or trackPageController)
     */
    private void exitReview(VBox review, ScreenControl controller) {
        if (controller instanceof ModerationPageController) {
            ModerationPageController track = (ModerationPageController) ScreenNavigator.getController();
            track.reviewClosed(review);
        } else {
            TrackPageController track = (TrackPageController) ScreenNavigator.getController();
            track.reviewClosed(review);
        }

    }
}

