package com.papantsh.onlineshop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class PaymentController {
    
    @FXML private Label orderIdLabel;
    @FXML private Label amountLabel;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private TextArea instructionsText;
    @FXML private Label statusLabel;
    
    private int orderId;
    private double amount;
    
    @FXML
    private void initialize() {
        // Setup payment methods
        paymentMethodCombo.getItems().addAll(
            "Bank Transfer",
            "TeleBirr / CBE Birr", 
            "Cash on Delivery"
        );
        
        paymentMethodCombo.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> updateInstructions(newVal)
        );
        
        paymentMethodCombo.getSelectionModel().selectFirst();
    }
    
    public void setOrderData(int orderId, double amount) {
        this.orderId = orderId;
        this.amount = amount;
        
        orderIdLabel.setText("Order #" + orderId);
        amountLabel.setText(String.format("%.2f Birr", amount));
    }
    
    private void updateInstructions(String method) {
        if (method == null) return;
        
        switch (method) {
            case "Bank Transfer":
                instructionsText.setText(
                    "💳 BANK TRANSFER INSTRUCTIONS:\n" +
                    "─────────────────────────────\n" +
                    "1. Go to your bank (CBE, Awash, Dashen, etc.)\n" +
                    "2. Transfer " + String.format("%.2f", amount) + " Birr to:\n" +
                    "   Bank: Commercial Bank of Ethiopia\n" +
                    "   Account: 1000 2345 6789\n" +
                    "   Name: Papantsh Online Shop\n" +
                    "3. Use 'ORDER#" + orderId + "' as reference\n" +
                    "4. Take screenshot of receipt\n" +
                    "5. Send to admin on Telegram: @papantsh_support\n\n" +
                    "✅ Your order will be confirmed within 24 hours."
                );
                break;
                
            case "TeleBirr / CBE Birr":
                instructionsText.setText(
                    "📱 MOBILE PAYMENT INSTRUCTIONS:\n" +
                    "─────────────────────────────\n" +
                    "1. Open TeleBirr or CBE Birr app\n" +
                    "2. Send " + String.format("%.2f", amount) + " Birr to:\n" +
                    "   Phone: 0911 234 567\n" +
                    "   Name: Papantsh Shop\n" +
                    "3. Add note: 'Order #" + orderId + "'\n" +
                    "4. Take screenshot of transaction\n" +
                    "5. Send to admin on Telegram\n\n" +
                    "✅ Confirmation within 2-3 hours."
                );
                break;
                
            case "Cash on Delivery":
                instructionsText.setText(
                    "💰 CASH ON DELIVERY:\n" +
                    "─────────────────────────────\n" +
                    "1. Only available in Addis Ababa\n" +
                    "2. Delivery fee: 50 Birr (added to total)\n" +
                    "3. Total to pay: " + String.format("%.2f", amount + 50) + " Birr\n" +
                    "4. Pay when item arrives at your address\n" +
                    "5. Have exact amount ready\n\n" +
                    "📞 Delivery agent will call: " + getDeliveryPhone() + "\n" +
                    "🚚 Delivery in 2-3 business days."
                );
                break;
        }
    }
    
    private String getDeliveryPhone() {
        try (Connection conn = DBHandler.connect()) {
            String sql = "SELECT delivery_phone FROM orders WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getString("delivery_phone");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "0911 234 567";
    }
    
    @FXML
    private void handleSubmitPayment() {
        String method = paymentMethodCombo.getValue();
        
        if (method == null || method.isEmpty()) {
            statusLabel.setText("Please select a payment method.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        
        // Update payment method in database
        if (updatePaymentMethod(method)) {
            statusLabel.setText("Payment method recorded. Follow instructions above.");
            statusLabel.setStyle("-fx-text-fill: green;");
            
            // Show success message
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Payment Method Selected");
            successAlert.setHeaderText("Follow the instructions");
            successAlert.setContentText(
                "Payment method: " + method + "\n" +
                "Order #: " + orderId + "\n" +
                "Amount: " + String.format("%.2f", amount) + " Birr\n\n" +
                "Please complete payment as per instructions.\n" +
                "Admin will confirm your payment soon."
            );
            
            successAlert.showAndWait();
            
            // Return to home
            new SceneController(Main.mainStage).switchTo("user_home.fxml");
        } else {
            statusLabel.setText("Failed to save payment method.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    private boolean updatePaymentMethod(String method) {
        try (Connection conn = DBHandler.connect()) {
            String sql = "UPDATE payments SET payment_method = ? WHERE order_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, method);
                ps.setInt(2, orderId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @FXML
    private void handleCancel() {
        new SceneController(Main.mainStage).switchTo("user_home.fxml");
    }
    
    @FXML
    private void onPrev() {
        new SceneController(Main.mainStage).switchTo("cart.fxml");
    }
}