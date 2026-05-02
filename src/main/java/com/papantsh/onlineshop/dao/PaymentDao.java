package com.papantsh.onlineshop.dao;

import com.papantsh.onlineshop.models.Payment;
import com.papantsh.onlineshop.models.PaymentMethod;
import com.papantsh.onlineshop.models.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentDao {
    // Payment methods
    List<PaymentMethod> getAllPaymentMethods();
    PaymentMethod getPaymentMethodById(int id);
    PaymentMethod getPaymentMethodByName(String name);
    
    // Payments
    int createPayment(Payment payment);
    Payment getPaymentById(int id);
    Payment getPaymentByOrderId(int orderId);
    List<Payment> getPaymentsByUserId(int userId);
    boolean updatePaymentStatus(int paymentId, String status, String gatewayResponse);
    List<Payment> getPaymentsByStatus(String status);
    
    // Transactions
    int createTransaction(Transaction transaction);
    boolean updateTransactionStatus(int transactionId, String status, String responseData);
    List<Transaction> getTransactionsByPaymentId(int paymentId);
    
    // Reports
    BigDecimal getTotalRevenue();
    BigDecimal getRevenueByPaymentMethod(int paymentMethodId);
    int getPaymentCountByStatus(String status);
}