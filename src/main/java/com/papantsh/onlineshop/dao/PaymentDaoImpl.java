package com.papantsh.onlineshop.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.papantsh.onlineshop.DBHandler;
import com.papantsh.onlineshop.models.Payment;
import com.papantsh.onlineshop.models.PaymentMethod;
import com.papantsh.onlineshop.models.Transaction;

public class PaymentDaoImpl implements PaymentDao {
    private Connection connection;
    
    public PaymentDaoImpl() {
        this.connection = DBHandler.getConnection();
    }
    
    @Override
    public List<PaymentMethod> getAllPaymentMethods() {
        List<PaymentMethod> methods = new ArrayList<>();
        String sql = "SELECT * FROM payment_methods WHERE is_active = 1 ORDER BY name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PaymentMethod method = new PaymentMethod(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getBoolean("is_active"),
                    rs.getString("icon_url")
                );
                methods.add(method);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return methods;
    }
    
    @Override
    public PaymentMethod getPaymentMethodById(int id) {
        String sql = "SELECT * FROM payment_methods WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new PaymentMethod(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getBoolean("is_active"),
                    rs.getString("icon_url")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public int createPayment(Payment payment) {
        String sql = "INSERT INTO payments (order_id, user_id, payment_method_id, amount, status, payment_date, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, payment.getOrderId());
            pstmt.setInt(2, payment.getUserId());
            pstmt.setInt(3, payment.getPaymentMethodId());
            pstmt.setBigDecimal(4, payment.getAmount());
            pstmt.setString(5, payment.getStatus());
            pstmt.setTimestamp(6, Timestamp.valueOf(payment.getPaymentDate()));
            pstmt.setString(7, payment.getNotes());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    @Override
    public boolean updatePaymentStatus(int paymentId, String status, String gatewayResponse) {
        String sql = "UPDATE payments SET status = ?, gateway_response = ?, transaction_id = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, gatewayResponse);
            
            // Generate transaction ID if not exists
            if (gatewayResponse != null && gatewayResponse.contains("transaction")) {
                pstmt.setString(3, "TXN" + System.currentTimeMillis());
            } else {
                pstmt.setNull(3, Types.VARCHAR);
            }
            
            pstmt.setInt(4, paymentId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public int createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (payment_id, action, amount, status, response_data, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, transaction.getPaymentId());
            pstmt.setString(2, transaction.getAction());
            pstmt.setBigDecimal(3, transaction.getAmount());
            pstmt.setString(4, transaction.getStatus());
            pstmt.setString(5, transaction.getResponseData());
            pstmt.setTimestamp(6, Timestamp.valueOf(transaction.getCreatedAt()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public PaymentMethod getPaymentMethodByName(String name) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentMethodByName'");
    }

    @Override
    public Payment getPaymentById(int id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentById'");
    }

    @Override
    public Payment getPaymentByOrderId(int orderId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentByOrderId'");
    }

    @Override
    public List<Payment> getPaymentsByUserId(int userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentsByUserId'");
    }

    @Override
    public List<Payment> getPaymentsByStatus(String status) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentsByStatus'");
    }

    @Override
    public boolean updateTransactionStatus(int transactionId, String status, String responseData) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateTransactionStatus'");
    }

    @Override
    public List<Transaction> getTransactionsByPaymentId(int paymentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTransactionsByPaymentId'");
    }

    @Override
    public BigDecimal getTotalRevenue() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTotalRevenue'");
    }

    @Override
    public BigDecimal getRevenueByPaymentMethod(int paymentMethodId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRevenueByPaymentMethod'");
    }

    @Override
    public int getPaymentCountByStatus(String status) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPaymentCountByStatus'");
    }
    
    // Implement other methods similarly...
}