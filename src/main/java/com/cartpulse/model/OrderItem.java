package com.cartpulse.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     private Long id;
    @JsonIgnore @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "order_id", nullable = false) private Order order;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(name = "product_name_snapshot", nullable = false, length = 160)     private String productNameSnapshot;
    @Column(name = "unit_price_snapshot", nullable = false, precision = 10, scale = 2)     private BigDecimal unitPriceSnapshot;
    @Column(nullable = false)     private int quantity;
    @Column(name = "line_total", nullable = false, precision = 10, scale = 2)     private BigDecimal lineTotal;
}
