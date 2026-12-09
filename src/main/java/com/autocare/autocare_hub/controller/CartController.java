package com.autocare.autocare_hub.controller;

import com.autocare.autocare_hub.discount.DiscountPolicy;
import com.autocare.autocare_hub.discount.DiscountResolver;
import com.autocare.autocare_hub.model.CartItem;
import com.autocare.autocare_hub.model.Order;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.service.CartService;
import com.autocare.autocare_hub.service.OrderService;
import com.autocare.autocare_hub.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;
    private final DiscountResolver discountResolver;

    public CartController(CartService cartService,
                          OrderService orderService,
                          UserService userService,
                          DiscountResolver discountResolver) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
        this.discountResolver = discountResolver;
    }

    @GetMapping
    public String viewCart(Principal principal,
                           @RequestParam(required = false) String promo,
                           Model model) {
        populateCartModel(principal.getName(), promo, model);
        return "cart";
    }

    @PostMapping("/add/{serviceId}")
    public String addToCart(Principal principal,
                            @PathVariable Long serviceId,
                            RedirectAttributes redirectAttributes) {
        cartService.addToCart(principal.getName(), serviceId);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга добавлена в корзину!");
        return "redirect:/catalog";
    }

    @PostMapping("/item/{id}/change")
    public String changeQuantity(Principal principal,
                                 @PathVariable Long id,
                                 @RequestParam int delta) {
        cartService.changeQuantity(principal.getName(), id, delta);
        return "redirect:/cart";
    }

    @PostMapping("/item/{id}/delete")
    public String removeItem(Principal principal,
                             @PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        cartService.removeItem(principal.getName(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Позиция удалена из корзины.");
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(Principal principal,
                           @RequestParam(required = false) String promoCode,
                           @RequestParam String demoCardNumber,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.checkout(principal.getName(), promoCode, demoCardNumber);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Заказ #" + order.getId() + " оплачен! Статус: " + order.getStatus());
            return "redirect:/cabinet";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateCartModel(principal.getName(), promoCode, model);
            return "cart";
        }
    }

    private void populateCartModel(String email, String promo, Model model) {
        User user = userService.findByEmail(email);
        List<CartItem> items = cartService.getCartItems(email);
        BigDecimal subtotal = cartService.calculateSubtotal(items);
        int totalQty = items.stream().mapToInt(CartItem::getQuantity).sum();

        DiscountPolicy policy = discountResolver.resolve(promo, totalQty);
        BigDecimal discount = policy.calculateDiscount(subtotal);
        BigDecimal finalAmount = subtotal.subtract(discount).max(BigDecimal.ZERO);

        model.addAttribute("user", user);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountDescription", policy.getDescription());
        model.addAttribute("discountAmount", discount);
        model.addAttribute("finalAmount", finalAmount);
        model.addAttribute("promo", promo == null ? "" : promo);
    }
}