package com.autocare.autocare_hub.discount;

import java.math.BigDecimal;

public interface DiscountPolicy {
    BigDecimal calculateDiscount(BigDecimal subtotal);
    String getDescription();
}