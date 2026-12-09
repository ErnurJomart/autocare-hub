package com.autocare.autocare_hub.discount;

import java.math.BigDecimal;

public class NoDiscountPolicy implements DiscountPolicy {

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }

    @Override
    public String getDescription() {
        return "Без скидки";
    }
}