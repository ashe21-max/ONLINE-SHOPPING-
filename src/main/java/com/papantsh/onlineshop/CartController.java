package com.papantsh.onlineshop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.converter.IntegerStringConverter;

public class CartController {

    @FXML private TableView<CartItem> tableCart;
    @FXML private TableColumn<CartItem, String> colImage;
    @FXML private TableColumn<CartItem, String> colProduct;
    @FXML private TableColumn<CartItem, Double> colPrice;
    @FXML private TableColumn<CartItem, Integer> colQuantity;
    @FXML private TableColumn<CartItem, Double> colTotal;
    @FXML private TableColumn<CartItem, Void> colRemove;

    @FXML private Button btnContinue;
    @FXML private Button btnCheckout;
    @FXML private Button btnSaveForLater;
    @FXML private Label statusLabel;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTax;
    @FXML private Label lblTotalAmount;
    @FXML private TextField tfDeliveryAddress;
    @FXML private TextField tfDeliveryPhone;

    private ObservableList<CartItem> cartList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        System.out.println("=== CartController INITIALIZING ===");
        
        tableCart.setEditable(true);

        colImage.setCellFactory(col -> new TableCell<>() {
            private final ImageView iv = new ImageView();
            { iv.setFitWidth(80); iv.setFitHeight(60); iv.setPreserveRatio(true); }
            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);
                if (empty || path == null || path.isBlank()) { 
                    setGraphic(null); 
                } else { 
                    try { 
                        iv.setImage(new Image(new java.io.File(path).toURI().toString(), 80, 60, true, true)); 
                        setGraphic(iv); 
                    } catch (Exception ex) { 
                        setGraphic(null); 
                    } 
                }
            }
        });

        colImage.setCellValueFactory(data -> data.getValue().imagePathProperty());
        colProduct.setCellValueFactory(data -> data.getValue().productNameProperty());
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty().asObject());

        colQuantity.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        colQuantity.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQuantity.setOnEditCommit(ev -> {
            CartItem item = ev.getRowValue();
            int newQty = ev.getNewValue() <= 0 ? 1 : ev.getNewValue();
            item.setQuantity(newQty);
            try (Connection conn = DBHandler.connect(); 
                 PreparedStatement ps = conn.prepareStatement("UPDATE cart SET quantity = ? WHERE id = ?")) {
                ps.setInt(1, newQty); 
                ps.setInt(2, item.getId()); 
                ps.executeUpdate();
            } catch (SQLException ex) { 
                statusLabel.setText("Error updating quantity: " + ex.getMessage()); 
            }
            tableCart.refresh(); 
            updateSummary();
        });

        colTotal.setCellValueFactory(data -> data.getValue().totalProperty().asObject());

        colRemove.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("✖");
            { 
                btn.setOnAction(e -> { 
                    CartItem item = getTableView().getItems().get(getIndex()); 
                    removeItem(item); 
                }); 
            }
            @Override 
            protected void updateItem(Void v, boolean empty) { 
                super.updateItem(v, empty); 
                setGraphic(empty ? null : btn); 
            }
        });

        loadCart();

        btnContinue.setOnAction(e -> new SceneController(Main.mainStage).switchTo("product_list.fxml"));
        btnCheckout.setOnAction(e -> doCheckout());
        btnSaveForLater.setOnAction(e -> { 
            statusLabel.setText("Save for later not implemented yet."); 
        });
    }

    private void removeItem(CartItem selected) {
        if (selected == null) return;
        String sql = "DELETE FROM cart WHERE id=?";
        try (Connection conn = DBHandler.connect(); 
             PreparedStatement ps = conn.prepareStatement(sql)) { 
            ps.setInt(1, selected.getId()); 
            ps.executeUpdate(); 
            loadCart(); 
            statusLabel.setStyle("-fx-text-fill: green;"); 
            statusLabel.setText("Item removed successfully."); 
        } catch (SQLException ex) { 
            statusLabel.setText("Error: " + ex.getMessage()); 
        }
    }

    @FXML
    private void doCheckout() {
        System.out.println("=== CHECKOUT BUTTON CLICKED ===");
        
        int userId = CurrentSession.getUserId(); 
        if (userId <= 0) { 
            statusLabel.setText("Please login to checkout."); 
            return; 
        }
        
        if (cartList.isEmpty()) { 
            statusLabel.setText("Cart is empty."); 
            return; 
        }
        
        // Validate delivery information
        if (!validateDeliveryInfo()) {
            return;
        }
        
        double totalPrice = cartList.stream().mapToDouble(CartItem::getTotal).sum();
        
        // Show confirmation dialog
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Proceed to Payment");
        confirmAlert.setHeaderText("Order Summary");
        confirmAlert.setContentText(String.format(
            "Total Amount: %.2f Birr\n\n" +
            "Delivery to: %s\n" +
            "Phone: %s\n\n" +
            "Click OK to proceed to payment options.",
            totalPrice,
            tfDeliveryAddress.getText().trim(),
            tfDeliveryPhone.getText().trim()
        ));
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Process order and go to payment
                processOrderAndPayment(totalPrice);
            }
        });
    }

    // ============== PAYMENT METHODS ==============

    // Delivery validation
    private boolean validateDeliveryInfo() {
        if (tfDeliveryAddress.getText() == null || tfDeliveryAddress.getText().trim().isEmpty()) {
            statusLabel.setText("Please enter delivery address.");
            statusLabel.setStyle("-fx-text-fill: red;");
            tfDeliveryAddress.requestFocus();
            return false;
        }
        
        if (tfDeliveryPhone.getText() == null || tfDeliveryPhone.getText().trim().isEmpty()) {
            statusLabel.setText("Please enter phone number.");
            statusLabel.setStyle("-fx-text-fill: red;");
            tfDeliveryPhone.requestFocus();
            return false;
        }
        
        // Basic phone validation for Ethiopia
        String phone = tfDeliveryPhone.getText().trim();
        if (!phone.matches("09\\d{8}")) {
            statusLabel.setText("Please enter valid Ethiopian phone (09XXXXXXXX).");
            statusLabel.setStyle("-fx-text-fill: red;");
            tfDeliveryPhone.requestFocus();
            return false;
        }
        
        return true;
    }

    // Process order and payment
    private void processOrderAndPayment(double totalPrice) {
        int userId = CurrentSession.getUserId();
        String orderSql = "INSERT INTO orders (user_id, total_price, order_date, delivery_address, delivery_phone, status) VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?)";
        String orderItemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBHandler.connect()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement psOrder = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, userId);
                psOrder.setDouble(2, totalPrice);
                psOrder.setString(3, tfDeliveryAddress.getText().trim());
                psOrder.setString(4, tfDeliveryPhone.getText().trim());
                psOrder.setString(5, "PAYMENT_PENDING");
                psOrder.executeUpdate();
                
                try (ResultSet rs = psOrder.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Failed to obtain order id");
                    int orderId = rs.getInt(1);
                    
                    // Add order items
                    try (PreparedStatement psItem = conn.prepareStatement(orderItemSql)) {
                        for (CartItem item : cartList) { 
                            psItem.setInt(1, orderId); 
                            psItem.setInt(2, item.getProductId()); 
                            psItem.setInt(3, item.getQuantity()); 
                            psItem.setDouble(4, item.getPrice()); 
                            psItem.addBatch(); 
                        }
                        psItem.executeBatch();
                    }
                    
                    // Create payment record
                    createPaymentRecord(orderId, userId, totalPrice, conn);
                    
                    // Clear cart
                    try (PreparedStatement psClear = conn.prepareStatement("DELETE FROM cart WHERE user_id = ?")) { 
                        psClear.setInt(1, userId); 
                        psClear.executeUpdate(); 
                    }
                    
                    conn.commit();
                    
                    // Load payment page
                    loadPaymentPage(orderId, totalPrice);
                    
                    // Clear cart UI
                    cartList.clear();
                    tableCart.setItems(cartList);
                    updateSummary();
                    
                    statusLabel.setStyle("-fx-text-fill: green;");
                    statusLabel.setText("Order created! Proceed with payment.");
                }
            } catch (SQLException ex) { 
                conn.rollback(); 
                throw ex; 
            }
        } catch (SQLException ex) { 
            statusLabel.setText("Checkout failed: " + ex.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    // Create payment record
    private void createPaymentRecord(int orderId, int userId, double amount, Connection conn) throws SQLException {
        String sql = "INSERT INTO payments (order_id, user_id, amount, payment_method, status, transaction_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            ps.setDouble(3, amount);
            ps.setString(4, "NOT_SELECTED");
            ps.setString(5, "PENDING");
            ps.setString(6, "TXN-" + System.currentTimeMillis() + "-" + orderId);
            ps.executeUpdate();
        }
    }

    // Load payment page
    private void loadPaymentPage(int orderId, double totalAmount) {
        try {
            // Try to load payment.fxml
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/payment.fxml")
            );
            javafx.scene.Parent paymentRoot = loader.load();
            
            // Get controller and pass order data
            PaymentController paymentController = loader.getController();
            paymentController.setOrderData(orderId, totalAmount);
            
            // Switch scene
            javafx.stage.Stage stage = (javafx.stage.Stage) tableCart.getScene().getWindow();
            stage.getScene().setRoot(paymentRoot);
            
        } catch (Exception e) {
            // If payment page doesn't exist, show instructions
            System.err.println("Payment page not found, showing instructions: " + e.getMessage());
            showPaymentInstructions(orderId, totalAmount);
        }
    }

    // Show payment instructions
    private void showPaymentInstructions(int orderId, double totalAmount) {
        Alert paymentAlert = new Alert(Alert.AlertType.INFORMATION);
        paymentAlert.setTitle("Payment Instructions");
        paymentAlert.setHeaderText("Order #" + orderId + " Created Successfully!");
        paymentAlert.setContentText(
            "🛒 ORDER DETAILS:\n" +
            "─────────────────────\n" +
            "Order ID: #" + orderId + "\n" +
            "Total Amount: " + String.format("%.2f", totalAmount) + " Birr\n" +
            "Delivery Address: " + tfDeliveryAddress.getText() + "\n" +
            "Phone: " + tfDeliveryPhone.getText() + "\n\n" +
            
            "💳 PAYMENT METHODS:\n" +
            "─────────────────────\n" +
            "1️⃣ BANK TRANSFER:\n" +
            "   Bank: Commercial Bank of Ethiopia\n" +
            "   Account: 1000 2345 6789\n" +
            "   Name: Papantsh Online Shop\n" +
            "   Reference: ORDER#" + orderId + "\n\n" +
            
            "2️⃣ TELEBIRR / CBE BIRR:\n" +
            "   Phone: 0911 234 567\n" +
            "   Name: Papantsh Shop\n" +
            "   Note: Order #" + orderId + "\n\n" +
            
            "📞 CONTACT AFTER PAYMENT:\n" +
            "Phone: 0911 234 567\n" +
            "Telegram: @papantsh_support\n\n" +
            
            "✅ Your order will be shipped after payment confirmation."
        );
        
        paymentAlert.getDialogPane().setPrefSize(500, 600);
        paymentAlert.showAndWait();
        
        // After showing instructions, go to user home
        new SceneController(Main.mainStage).switchTo("user_home.fxml");
    }

    // ============== CART METHODS ==============

    private void loadCart() {
        cartList.clear();
        String sql = "SELECT c.id, p.name, c.quantity, p.price, c.quantity * p.price AS total, p.id AS productId, p.image_path " +
                     "FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id=?";
        int userId = CurrentSession.getUserId();
        if (userId <= 0) { 
            statusLabel.setText("Please login to view cart."); 
            tableCart.setItems(cartList); 
            updateSummary(); 
            return; 
        }
        try (Connection conn = DBHandler.connect(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { 
                    CartItem item = new CartItem(
                        rs.getInt("id"), 
                        rs.getInt("productId"), 
                        rs.getString("name"), 
                        rs.getInt("quantity"), 
                        rs.getDouble("price"), 
                        rs.getString("image_path")
                    ); 
                    cartList.add(item); 
                }
                tableCart.setItems(cartList); 
                updateSummary();
            }
        } catch (SQLException e) { 
            statusLabel.setText("Error loading cart: " + e.getMessage()); 
        }
    }

    private void updateSummary() {
        double subtotal = cartList.stream().mapToDouble(CartItem::getTotal).sum();
        double tax = subtotal * 0.15; 
        double total = subtotal + tax;
        lblSubtotal.setText(String.format("%.2f Birr", subtotal)); 
        lblTax.setText(String.format("%.2f Birr", tax)); 
        lblTotalAmount.setText(String.format("%.2f Birr", total));
    }
    
    @FXML
    private void onPrev() { 
        new SceneController(Main.mainStage).switchTo("dashboard.fxml"); 
    }
    
    @FXML
    private void onNext() { 
        new SceneController(Main.mainStage).switchTo("product_list.fxml"); 
    }
}