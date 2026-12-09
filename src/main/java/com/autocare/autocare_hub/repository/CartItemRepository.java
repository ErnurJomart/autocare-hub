package com.autocare.autocare_hub.repository;

import com.autocare.autocare_hub.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserIdOrderByIdAsc(Long userId);
    Optional<CartItem> findByUserIdAndServiceItemId(Long userId, Long serviceItemId);
    void deleteByUserId(Long userId);
}