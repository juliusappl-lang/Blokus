package de.blokus.gui.controller;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.DeleteAccountDialog;
import de.blokus.gui.SceneManager;
import de.blokus.gui.Toast;
import de.blokus.gui.service.SessionStore;
import de.blokus.network.server.NetworkManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controller for the profile screen, handling avatar selection, theme switching
 * and account credential updates.
 *
 * @author lohuber
 */
public class ProfileController {

    private static final Logger LOG = Logger.getLogger(ProfileController.class.getName());

    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private ImageView logoImage;
    @FXML private Pane particleLayer;
    @FXML private VBox contentCard;

    @FXML private ImageView avatarImage;
    @FXML private Label usernameDisplayLabel;
    @FXML private Button changeAvatarButton;
    @FXML private Button deleteAccountButton;
    @FXML private Button backToMenuButton;

    @FXML private Label accountTitleLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField currentPasswordField;
    @FXML private TextField currentPasswordTextField;
    @FXML private ImageView currentPasswordEye;
    @FXML private PasswordField newPasswordField;
    @FXML private TextField newPasswordTextField;
    @FXML private ImageView newPasswordEye;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField confirmPasswordTextField;
    @FXML private ImageView confirmPasswordEye;
    @FXML private Button saveChangesButton;
    @FXML private Button cancelButton;

    @FXML private ImageView themeClassicImage;
    @FXML private Label themeClassicLabel;
    @FXML private ImageView themeRetroImage;
    @FXML private Label themeRetroLabel;
    @FXML private ImageView themeFutureImage;
    @FXML private Label themeFutureLabel;

    @FXML private StackPane themeClassicCard;
    @FXML private StackPane themeRetroCard;
    @FXML private StackPane themeFutureCard;

    @FXML private Label themeClassicCheckmark;
    @FXML private Label themeRetroCheckmark;
    @FXML private Label themeFutureCheckmark;

    private String currentSelectedThemeName = "classic";

    /**
     * Initializes the profile view, binds background sizes, sets up animations
     * and loads the saved avatar and theme selection.
     *
     * @author lohuber
     */
    @FXML
    private void initialize() {
        if (backgroundImage != null && rootPane != null) {
            backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
            backgroundImage.setPreserveRatio(false);
            backgroundImage.setEffect(new GaussianBlur(8));
            backgroundImage.setPickOnBounds(false);
        }

        if (vignetteLayer != null && rootPane != null) {
            vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
        }

        if (logoImage.getImage() == null) {
            logoImage.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
        }

        if (contentCard != null) {
            contentCard.setOpacity(0);
            contentCard.setTranslateY(28);
            new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(contentCard.opacityProperty(), 0),
                            new KeyValue(contentCard.translateYProperty(), 28)),
                    new KeyFrame(Duration.millis(700),
                            new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
            ).play();
        }

        UiAnimations.setupButtonHoverAnimation(changeAvatarButton);
        UiAnimations.clickButtonSound(changeAvatarButton);
        changeAvatarButton.setOnAction(e -> onChangeAvatarClicked());
        UiAnimations.clickButtonSound(changeAvatarButton);
        UiAnimations.setupButtonHoverAnimation(deleteAccountButton);
        UiAnimations.clickButtonSound(deleteAccountButton);
        UiAnimations.setupButtonHoverAnimation(backToMenuButton);
        UiAnimations.clickButtonSound(backToMenuButton);
        UiAnimations.setupButtonHoverAnimation(cancelButton);
        UiAnimations.clickButtonSound(cancelButton);
        UiAnimations.setupButtonHoverAnimation(saveChangesButton);
        UiAnimations.clickButtonSound(saveChangesButton);

        if (particleLayer != null && rootPane != null) {
            BackgroundAnimations.startFallingPieces(particleLayer, rootPane);
        }

        setupPasswordEye(currentPasswordField, currentPasswordTextField, currentPasswordEye);
        setupPasswordEye(newPasswordField, newPasswordTextField, newPasswordEye);
        setupPasswordEye(confirmPasswordField, confirmPasswordTextField, confirmPasswordEye);

        updateUsernameDisplay();

        Integer themeIndexOrNull = SessionStore.getCurrentThemeIndex();
        int currentThemeIndex = (themeIndexOrNull != null) ? themeIndexOrNull : 1;
        String themeName = indexToThemeName(currentThemeIndex);
        selectThemeCard(themeName);
        currentSelectedThemeName = themeName;

        int savedAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
        updateAvatarImage(savedAvatarIndex);
    }

    /**
     * Configures a password eye icon to toggle password visibility when pressed and held.
     *
     * @author lohuber
     */
    private void setupPasswordEye(PasswordField passwordField, TextField textField, ImageView eyeIcon) {
        if (passwordField == null || textField == null || eyeIcon == null) return;

        textField.textProperty().bindBidirectional(passwordField.textProperty());

        eyeIcon.setOnMousePressed(e -> {
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            textField.setVisible(true);
            textField.setManaged(true);
        });

        eyeIcon.setOnMouseReleased(e -> {
            textField.setVisible(false);
            textField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
        });

        eyeIcon.setOnMouseExited(e -> {
            textField.setVisible(false);
            textField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
        });
    }

    /**
     * Sets the theme to classic and saves the selection.
     *
     * @author lohuber
     */
    @FXML
    private void onThemeClassicClicked() {
        selectThemeCard("classic");
    }

    /**
     * Sets the theme to retro and saves the selection.
     *
     * @author lohuber
     */
    @FXML
    private void onThemeRetroClicked() {
        selectThemeCard("retro");
    }

    /**
     * Sets the theme to future and saves the selection.
     *
     * @author lohuber
     */
    @FXML
    private void onThemeFutureClicked() {
        selectThemeCard("future");
    }

    /**
     * Updates theme card visuals and checkmarks based on the provided theme name
     * and stores the selection in currentSelectedThemeName for later persistence.
     *
     * @author lohuber
     */
    private void selectThemeCard(String themeKey) {
        currentSelectedThemeName = themeKey;
        de.blokus.gui.ThemeManager.apply(themeKey);
        SessionStore.setCurrentThemeIndex(themeNameToIndex(themeKey));
        if (themeClassicCard == null || themeRetroCard == null || themeFutureCard == null) {
            return;
        }

        themeClassicCard.getStyleClass().remove("theme-card-selected");
        themeRetroCard.getStyleClass().remove("theme-card-selected");
        themeFutureCard.getStyleClass().remove("theme-card-selected");

        themeClassicCheckmark.setVisible(false);
        themeClassicCheckmark.setManaged(false);
        themeRetroCheckmark.setVisible(false);
        themeRetroCheckmark.setManaged(false);
        themeFutureCheckmark.setVisible(false);
        themeFutureCheckmark.setManaged(false);

        switch (themeKey) {
            case "retro" -> {
                themeRetroCard.getStyleClass().add("theme-card-selected");
                themeRetroCheckmark.setVisible(true);
                themeRetroCheckmark.setManaged(true);
            }
            case "future" -> {
                themeFutureCard.getStyleClass().add("theme-card-selected");
                themeFutureCheckmark.setVisible(true);
                themeFutureCheckmark.setManaged(true);
            }
            default -> {
                themeClassicCard.getStyleClass().add("theme-card-selected");
                themeClassicCheckmark.setVisible(true);
                themeClassicCheckmark.setManaged(true);
            }
        }
    }

    /**
     * Converts a theme name to its corresponding database index.
     *
     * @author lohuber
     */
    private int themeNameToIndex(String themeName) {
        return switch (themeName) {
            case "classic" -> 1;
            case "retro"   -> 2;
            case "future"  -> 3;
            default        -> 1;
        };
    }

    /**
     * @author lohuber
     */
    private String indexToThemeName(int themeIndex) {
        return switch (themeIndex) {
            case 1  -> "classic";
            case 2  -> "retro";
            case 3  -> "future";
            default -> "classic";
        };
    }

    /**
     * Saves the selected theme index to the database for the current user.
     *
     * @author lohuber
     */
    private void saveThemeToDatabase(int themeIndex) {
        Integer userId = SessionStore.getCurrentUserId();
        if (userId == null) {
            LOG.warning("User ID not available when saving theme");
            return;
        }

        try {
            LOG.log(Level.FINE,
                    "Saving theme for userId={0}, themeIndex={1}",
                    new Object[] {userId, themeIndex});

            HttpClient client = HttpClient.newHttpClient();
            String url = NetworkManager.getBaseUrl() + "/users/update-theme/" + userId;

            de.blokus.shared.User userUpdate = new de.blokus.shared.User();
            userUpdate.setThemeIndex(themeIndex);

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(userUpdate);

            String username = SessionStore.getCurrentUsername();
            String password = SessionStore.getCurrentPassword();
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            String authHeader = "Basic " + encodedAuth;

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                LOG.log(Level.FINE, "Theme saved to database: themeIndex={0}", themeIndex);
            } else {
                LOG.log(Level.WARNING, "Failed to save theme: status {0}", resp.statusCode());
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error saving theme to database", e);
        }
    }

    /**
     * Opens the avatar selection overlay for the current user.
     *
     * @author lohuber
     */
    private void onChangeAvatarClicked() {
        AvatarSelectOverlay.getInstance().show(
                rootPane,
                AvatarSelectOverlay.getCurrentSelectedAvatarIndex(),
                avatarIndex -> updateAvatarImage(avatarIndex)
        );
    }

    /**
     * Updates the avatar image displayed on the profile screen and saves the selection to the database.
     *
     * @author lohuber
     */
    private void updateAvatarImage(int avatarIndex) {
        try {
            String avatarFile = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
            AvatarSelectOverlay.setAvatarImage(avatarImage, avatarFile, 145.0);
            AvatarSelectOverlay.setCurrentSelectedAvatarIndex(avatarIndex);
            saveAvatarToDatabase(avatarIndex);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error loading avatar with index: " + avatarIndex, e);
        }
    }

    /**
     * Persists the given avatar index to the database for the current user.
     *
     * @author lohuber
     */
    private void saveAvatarToDatabase(int avatarIndex) {
        Integer userId = SessionStore.getCurrentUserId();
        if (userId == null) {
            LOG.warning("User ID not available when saving avatar");
            return;
        }

        try {
            LOG.log(Level.FINE,
                    "Saving avatar for userId={0}, avatarIndex={1}",
                    new Object[] {userId, avatarIndex});

            HttpClient client = HttpClient.newHttpClient();
            String url = NetworkManager.getBaseUrl() + "/users/update-avatar/" + userId;

            de.blokus.shared.User userUpdate = new de.blokus.shared.User();
            userUpdate.setAvatarIndex(avatarIndex);

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(userUpdate);

            String username = SessionStore.getCurrentUsername();
            String password = SessionStore.getCurrentPassword();
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            String authHeader = "Basic " + encodedAuth;

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                LOG.log(Level.FINE, "Avatar saved to database: avatarIndex={0}", avatarIndex);
            } else {
                LOG.log(Level.WARNING, "Failed to save avatar: status {0}", resp.statusCode());
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error saving avatar to database", e);
        }
    }

    /**
     * Saves the current avatar and theme to the database before navigating back to the home screen.
     *
     * @author lohuber
     */
    @FXML
    private void onBackToMenuClicked() {
        try {
            int currentAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
            saveAvatarToDatabase(currentAvatarIndex);

            int currentThemeIndex = themeNameToIndex(currentSelectedThemeName);
            saveThemeToDatabase(currentThemeIndex);

            Stage stage = SceneManager.getStage(rootPane);
            SceneManager.switchTo(stage, "HomeView.fxml");
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate to HomeView", e);
        }
    }

    /**
     * Opens the delete account confirmation dialog and removes the account on confirmation.
     *
     * @author sdyulger
     */
    @FXML
    private void ondeleteAccountClicked() {
        DeleteAccountDialog.show(rootPane, () -> {
            Integer userId = SessionStore.getCurrentUserId();
            if (userId == null) {
                LOG.warning("No user ID in session — cannot delete account.");
                return;
            }

            try {
                HttpClient client = HttpClient.newHttpClient();
                String url = NetworkManager.getBaseUrl() + "/users/" + userId;

                String username = SessionStore.getCurrentUsername();
                String password = SessionStore.getCurrentPassword();
                String auth = username + ":" + password;
                String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

                HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + encodedAuth)
                    .DELETE()
                    .build();

                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

                if (resp.statusCode() == 200) {
                    LOG.info("Account deleted successfully.");
                    SessionStore.clear();
                    Stage stage = SceneManager.getStage(rootPane);
                    javafx.application.Platform.runLater(() -> {
                        try {
                            SceneManager.switchTo(stage, "WelcomeView.fxml");
                        } catch (IOException e) {
                            LOG.log(Level.WARNING, "Failed to navigate to WelcomeView", e);
                        }
                    });
                } else {
                    LOG.log(Level.WARNING,
                            "Failed to delete account: status {0}",
                            resp.statusCode());
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Error deleting account", e);
            }
        });
    }

    /**
     * Validates and saves username and password changes to the database.
     *
     * @author sestreit
     */
    @FXML
    private void onSaveChangesClicked() {
        Integer userId = SessionStore.getCurrentUserId();
        if (userId == null) {
            LOG.warning("User ID not available when saving changes");
            Toast.showError(rootPane, "Error: User ID not available");
            return;
        }

        String newUsername = usernameField.getText().trim();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (newUsername.isEmpty() && newPassword.isEmpty()) {
            Toast.showInfo(rootPane, "Please enter at least one change");
            return;
        }

        if (!newPassword.isEmpty()) {
            if (newPassword.length() < 6) {
                Toast.showError(rootPane, "Password must be at least 6 characters");
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                Toast.showError(rootPane, "Passwords do not match");
                return;
            }
        }

        try {
            if (!newUsername.isEmpty()) {
                saveUsernameToDatabase(userId, newUsername);
                SessionStore.setCurrentUsername(newUsername);
                updateUsernameDisplay();
            }

            if (!newPassword.isEmpty()) {
                String hashedPassword = de.blokus.network.utils.SecurityUtils.hashPassword(newPassword);
                savePasswordToDatabase(userId, hashedPassword);
                SessionStore.setCurrentPassword(newPassword);
            }

            usernameField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            currentPasswordField.clear();

            Toast.showSuccess(rootPane, "Changes saved successfully!");
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error saving changes", e);
            Toast.showError(rootPane, "Error saving changes");
        }
    }

    /**
     * Sends a POST request to update the username in the database.
     *
     * @author sestreit
     */
    private void saveUsernameToDatabase(int userId, String newUsername) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            String url = NetworkManager.getBaseUrl() + "/users/update-username/" + userId;

            de.blokus.shared.User userUpdate = new de.blokus.shared.User();
            userUpdate.setUsername(newUsername);

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(userUpdate);

            String username = SessionStore.getCurrentUsername();
            String password = SessionStore.getCurrentPassword();
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            String authHeader = "Basic " + encodedAuth;

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                LOG.log(Level.FINE, "Username saved to database: {0}", newUsername);
            } else {
                LOG.log(Level.WARNING, "Failed to save username: status {0}", resp.statusCode());
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error saving username to database", e);
        }
    }

    /**
     * Sends a POST request to update the password hash in the database.
     *
     * @author sestreit
     */
    private void savePasswordToDatabase(int userId, String newPasswordHash) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            String url = NetworkManager.getBaseUrl() + "/users/update-password/" + userId;

            de.blokus.shared.User userUpdate = new de.blokus.shared.User();
            userUpdate.setPasswordHash(newPasswordHash);

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(userUpdate);

            String username = SessionStore.getCurrentUsername();
            String password = SessionStore.getCurrentPassword();
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            String authHeader = "Basic " + encodedAuth;

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                LOG.fine("Password saved to database");
            } else {
                LOG.log(Level.WARNING, "Failed to save password: status {0}", resp.statusCode());
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error saving password to database", e);
        }
    }

    /**
     * Clears all account information input fields.
     *
     * @author sestreit
     */
    @FXML
    private void onCancelClicked() {
        usernameField.clear();
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        currentPasswordTextField.clear();
        newPasswordTextField.clear();
        confirmPasswordTextField.clear();
    }

    /**
     * Refreshes the username label shown above the avatar with the current session username.
     * Called on init and after a successful username save.
     *
     * @author sestreit
     */
    private void updateUsernameDisplay() {
        if (usernameDisplayLabel == null) {
            return;
        }
        String name = SessionStore.getCurrentUsername();
        usernameDisplayLabel.setText(name == null || name.isBlank() ? "" : name);
    }
}