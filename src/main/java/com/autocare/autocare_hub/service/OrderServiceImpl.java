package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.discount.DiscountPolicy;
import com.autocare.autocare_hub.discount.DiscountResolver;
import com.autocare.autocare_hub.exception.ResourceNotFoundException;
import com.autocare.autocare_hub.model.CartItem;
import com.autocare.autocare_hub.model.Order;
import com.autocare.autocare_hub.model.OrderStatus;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.repository.CartItemRepository;
import com.autocare.autocare_hub.repository.OrderRepository;
import com.autocare.autocare_hub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final DiscountResolver discountResolver;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartItemRepository cartItemRepository,
                            UserRepository userRepository,
                            CartService cartService,
                            DiscountResolver discountResolver) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.discountResolver = discountResolver;
    }

    @Override
    @Transactional
    public Order checkout(String userEmail, String promoCode, String demoCardNumber) {
        User user = getUser(userEmail);
        List<CartItem> items = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Корзина пуста — добавьте хотя бы одну услугу");
        }

        // Проверка учебного 16-значного номера (без реальных карт)
        String digitsOnly = demoCardNumber == null ? "" : demoCardNumber.replaceAll("\\s+", "");
        if (!digitsOnly.matches("\\d{16}")) {
            throw new IllegalArgumentException("Тестовый номер карты должен содержать ровно 16 цифр (например, 0000 0000 0000 0000)");
        }

        // Серверный расчёт суммы и скидки через полиморфизм DiscountPolicy
        BigDecimal subtotal = cartService.calculateSubtotal(items);
        int totalQty = items.stream().mapToInt(CartItem::getQuantity).sum();
        DiscountPolicy policy = discountResolver.resolve(promoCode, totalQty);
        BigDecimal discount = policy.calculateDiscount(subtotal);
        BigDecimal finalAmount = subtotal.subtract(discount).max(BigDecimal.ZERO);

        // Проверка условного учебного баланса
        if (user.getDemoBalance().compareTo(finalAmount) < 0) {
            throw new IllegalArgumentException("Недостаточно средств на учебном балансе (" + user.getDemoBalance() + " ₸). Отказ без PAID_SIMULATED.");
        }

        // Списание баланса, создание заказа и очистка корзины
        user.setDemoBalance(user.getDemoBalance().subtract(finalAmount));
        userRepository.save(user);

        String summary = items.stream()
                .map(i -> i.getServiceItem().getTitle() + " ×" + i.getQuantity())
                .collect(Collectors.joining(", "));

        Order order = new Order(
                user, summary, subtotal,
                policy.getDescription(), discount, finalAmount,
                OrderStatus.PAID_SIMULATED
        );
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteByUserId(user.getId());
        return savedOrder;
    }

    @Override
    public List<Order> getUserOrders(String userEmail) {
        User user = getUser(userEmail);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}