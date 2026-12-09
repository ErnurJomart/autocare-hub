package com.autocare.autocare_hub.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ComboOrderDiscountPolicy implements DiscountPolicy {

    private static final BigDecimal RATE = new BigDecimal("0.15");

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        return subtotal.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescription() {
        return "Комплекс от 3 услуг (−15%)";
    }
}