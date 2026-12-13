package com.cartpulse.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name = "promo_codes")
@Getter
@Setter
@NoArgsConstructor
public class PromoCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     private Long id;
    @Column(nullable = false, unique = true, length = 40)     private String code;
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 15)     private DiscountType discountType;
    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)     private BigDecimal discountValue;
    @Column(name = "min_order_amount", nullable = false, precision = 10, scale = 2)     private BigDecimal minOrderAmount = BigDecimal.ZERO;
    @Column(name = "max_uses", nullable = false)     private int maxUses = 100;
    @Column(name = "used_count", nullable = false)     private int usedCount = 0;
    @Column(name = "expires_at", nullable = false)     private LocalDate expiresAt;
    @Column(name = "is_active", nullable = false)     private boolean active = true;
}
