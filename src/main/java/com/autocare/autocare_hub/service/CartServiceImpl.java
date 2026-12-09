package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.exception.ResourceNotFoundException;
import com.autocare.autocare_hub.model.CartItem;
import com.autocare.autocare_hub.model.ServiceItem;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.repository.CartItemRepository;
import com.autocare.autocare_hub.repository.ServiceItemRepository;
import com.autocare.autocare_hub.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;

    public CartServiceImpl(CartItemRepository cartItemRepository,
                           UserRepository userRepository,
                           ServiceItemRepository serviceItemRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public List<CartItem> getCartItems(String userEmail) {
        User user = getUser(userEmail);
        return cartItemRepository.findByUserIdOrderByIdAsc(user.getId());
    }

    @Override
    public void addToCart(String userEmail, Long serviceId) {
        User user = getUser(userEmail);
        ServiceItem service = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Услуга не найдена"));

        CartItem item = cartItemRepository.findByUserIdAndServiceItemId(user.getId(), service.getId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + 1);
                    return existing;
                })
                .orElseGet(() -> new CartItem(user, service, 1));

        cartItemRepository.save(item);
    }

    @Override
    public void changeQuantity(String userEmail, Long cartItemId, int delta) {
        User user = getUser(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId)
                .filter(c -> c.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Позиция корзины не найдена"));

        int updated = item.getQuantity() + delta;
        if (updated <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(updated);
            cartItemRepository.save(item);
        }
    }

    @Override
    public void removeItem(String userEmail, Long cartItemId) {
        User user = getUser(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId)
                .filter(c -> c.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Позиция корзины не найдена"));
        cartItemRepository.delete(item);
    }

    @Override
    public BigDecimal calculateSubtotal(List<CartItem> items) {
        return items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}