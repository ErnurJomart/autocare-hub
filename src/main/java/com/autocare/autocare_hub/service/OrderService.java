package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.model.Order;

import java.util.List;

public interface OrderService {
    Order checkout(String userEmail, String promoCode, String demoCardNumber);
    List<Order> getUserOrders(String userEmail);
}