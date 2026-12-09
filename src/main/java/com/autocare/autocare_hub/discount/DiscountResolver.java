package com.autocare.autocare_hub.discount;

import org.springframework.stereotype.Component;

@Component
public class DiscountResolver {

    public DiscountPolicy resolve(String promoCode, int totalQuantity) {
        if (totalQuantity >= 3) {
            return new ComboOrderDiscountPolicy();
        }
        if (promoCode != null && promoCode.trim().equalsIgnoreCase("AUTO10")) {
            return new PromoCodeDiscountPolicy();
        }
        return new NoDiscountPolicy();
    }
}