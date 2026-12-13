package com.cartpulse.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     private Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Column(nullable = false, length = 160)     private String name;
    @Column(nullable = false, columnDefinition = "TEXT")     private String description;
    @Column(nullable = false, precision = 10, scale = 2)     private BigDecimal price;
    @Column(name = "stock_quantity", nullable = false)     private int stockQuantity;
    @Column(name = "low_stock_threshold", nullable = false)     private int lowStockThreshold = 5;
    @Column(name = "image_url", length = 500)     private String imageUrl;
    @Column(name = "avg_rating", nullable = false, precision = 3, scale = 2)     private BigDecimal avgRating = BigDecimal.ZERO;
    @Column(name = "review_count", nullable = false)     private int reviewCount = 0;
    @Column(name = "is_active", nullable = false)     private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)     private LocalDateTime createdAt = LocalDateTime.now();
}
