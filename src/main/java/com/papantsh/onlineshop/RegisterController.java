package com.papantsh.onlineshop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label statusLabel;

    // Validation patterns - Add these at the top of your class
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^(?=.*[A-Za-z])[A-Za-z0-9_]{3,30}$"  // Must contain at least one letter
    );

    // Initialize method for real-time validation
    @FXML
    public void initialize() {
        // Clear any previous errors
        statusLabel.setText("");
        
        // Add real-time validation listeners
        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateUsernameField();
        });
        
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateEmailField();
        });
        
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePasswordField();
        });
        
        confirmPasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateConfirmPasswordField();
        });
    }

    @FXML
    private void onRegisterClick() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm = confirmPasswordField.getText().trim();

        // Clear previous styles
        clearFieldStyles();

        // Validate all fields
        boolean isValid = true;
        StringBuilder errorMessage = new StringBuilder();

        // Validate username
        if (username.isEmpty()) {
            errorMessage.append("• Username is required.\n");
            isValid = false;
            usernameField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (!isValidUsername(username)) {
            errorMessage.append("• Username must be 3-30 characters, contain at least one letter, and can include numbers and underscore.\n");
            isValid = false;
            usernameField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (DBHandler.isUsernameExists(username)) {
            errorMessage.append("• Username '" + username + "' is already taken.\n");
            isValid = false;
            usernameField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        }

        // Validate email
        if (email.isEmpty()) {
            errorMessage.append("• Email is required.\n");
            isValid = false;
            emailField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (!isValidEmail(email)) {
            errorMessage.append("• Invalid email format (must contain @ and domain). Example: user@example.com\n");
            isValid = false;
            emailField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (DBHandler.isEmailExists(email)) {
            errorMessage.append("• Email '" + email + "' is already registered.\n");
            isValid = false;
            emailField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        }

        // Validate password
        if (password.isEmpty()) {
            errorMessage.append("• Password is required.\n");
            isValid = false;
            passwordField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (!isValidPassword(password)) {
            errorMessage.append("• Password must be 6-10 characters and contain both letters and numbers.\n");
            isValid = false;
            passwordField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        }

        // Validate confirm password
        if (confirm.isEmpty()) {
            errorMessage.append("• Please confirm your password.\n");
            isValid = false;
            confirmPasswordField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        } else if (!password.equals(confirm)) {
            errorMessage.append("• Passwords do not match.\n");
            isValid = false;
            confirmPasswordField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
        }

        if (!isValid) {
            statusLabel.setText(errorMessage.toString());
            statusLabel.setTextFill(Color.RED);
            return;
        }

        // All validations passed, proceed with registration
        String hashed = DBHandler.hashPassword(password);
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBHandler.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, hashed);
            ps.setString(4, "USER");
            ps.executeUpdate();

            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("✓ Registration successful! Redirecting to login...");

            // Show green borders on successful registration
            usernameField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
            emailField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
            passwordField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
            confirmPasswordField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");

            // Redirect to login after short delay using JavaFX PauseTransition
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(ev -> {
                SceneController sc = new SceneController(Main.mainStage);
                sc.switchTo("login.fxml");
            });
            delay.play();

        } catch (SQLException e) {
            e.printStackTrace();
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("UNIQUE constraint") || msg.contains("UNIQUE") || msg.toLowerCase().contains("unique")) {
                statusLabel.setText("Username or email already exists.");
                statusLabel.setTextFill(Color.RED);
                
                // Highlight which field has the duplicate
                if (msg.toLowerCase().contains("username")) {
                    usernameField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
                } else if (msg.toLowerCase().contains("email")) {
                    emailField.setStyle("-fx-border-color: red; -fx-border-width: 1px;");
                }
            } else {
                statusLabel.setText("Registration error: " + e.getMessage());
                statusLabel.setTextFill(Color.RED);
            }
        }
    }

    @FXML
    private void onBackClick() {
        SceneController sc = new SceneController(Main.mainStage);
        sc.switchTo("login.fxml");
    }

    // Real-time validation methods
    private void validateUsernameField() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            usernameField.setStyle("");
        } else if (!isValidUsername(username)) {
            usernameField.setStyle("-fx-border-color: orange; -fx-border-width: 1px;");
        } else {
            usernameField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
        }
    }
    
    private void validateEmailField() {
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            emailField.setStyle("");
        } else if (!isValidEmail(email)) {
            emailField.setStyle("-fx-border-color: orange; -fx-border-width: 1px;");
        } else {
            emailField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
        }
    }
    
    private void validatePasswordField() {
        String password = passwordField.getText();
        if (password.isEmpty()) {
            passwordField.setStyle("");
        } else if (!isValidPassword(password)) {
            passwordField.setStyle("-fx-border-color: orange; -fx-border-width: 1px;");
        } else {
            passwordField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
        }
        
        // Also validate confirm password when password changes
        validateConfirmPasswordField();
    }
    
    private void validateConfirmPasswordField() {
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();
        
        if (confirm.isEmpty()) {
            confirmPasswordField.setStyle("");
        } else if (!password.equals(confirm)) {
            confirmPasswordField.setStyle("-fx-border-color: orange; -fx-border-width: 1px;");
        } else {
            confirmPasswordField.setStyle("-fx-border-color: green; -fx-border-width: 1px;");
        }
    }

    // Validation helper methods
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    private boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }
    
    private boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) return false;
        if (password.length() < 6 || password.length() > 10) return false;
        if (!password.matches(".*[A-Za-z].*")) return false; // Must have at least one letter
        if (!password.matches(".*\\d.*")) return false; // Must have at least one number
        return true;
    }
    
    private void clearFieldStyles() {
        usernameField.setStyle("");
        emailField.setStyle("");
        passwordField.setStyle("");
        confirmPasswordField.setStyle("");
    }
}