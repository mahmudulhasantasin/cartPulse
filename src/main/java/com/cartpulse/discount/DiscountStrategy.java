package com.cartpulse.discount;
import java.math.BigDecimal;
public interface DiscountStrategy {
    BigDecimal calculateDiscount(BigDecimal subtotal, BigDecimal discountValue);
}
