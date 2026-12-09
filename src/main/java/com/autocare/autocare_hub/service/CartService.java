package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

public interface CartService {
    List<CartItem> getCartItems(String userEmail);
    void addToCart(String userEmail, Long serviceId);
    void changeQuantity(String userEmail, Long cartItemId, int delta);
    void removeItem(String userEmail, Long cartItemId);
    BigDecimal calculateSubtotal(List<CartItem> items);
}