package com.cartpulse.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     private Long id;
    @Column(name = "order_number", nullable = false, unique = true, length = 40)     private String orderNumber;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "promo_code_id")
    private PromoCode promoCode;
    @Column(name = "subtotal_amount", nullable = false, precision = 10, scale = 2)     private BigDecimal subtotalAmount;
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)     private BigDecimal discountAmount = BigDecimal.ZERO;
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)     private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)     private OrderStatus status = OrderStatus.PENDING;
    @Column(name = "shipping_address", nullable = false, length = 500)     private String shippingAddress;
    @Column(name = "payment_method", nullable = false, length = 40)     private String paymentMethod;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
    @Column(name = "created_at", nullable = false, updatable = false)     private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at", nullable = false)     private LocalDateTime updatedAt = LocalDateTime.now();
}
