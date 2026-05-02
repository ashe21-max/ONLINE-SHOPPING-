package com.papantsh.onlineshop.dao;

import java.util.List;

public interface StatsDao {
    int getTotalProducts();
    int getTotalOrders();
    int getPendingOrders();
    int getTotalUsers();
    List<OrderSummary> getRecentOrders(int limit);
}
