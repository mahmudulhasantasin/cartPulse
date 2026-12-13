package com.cartpulse.repository;
import com.cartpulse.model.Order;
import com.cartpulse.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.seller JOIN FETCH o.customer LEFT JOIN FETCH o.promoCode LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product JOIN FETCH i.product.seller JOIN FETCH i.product.category WHERE o.customer.id = :customerId ORDER BY o.createdAt DESC")
    List<Order> findDetailedByCustomerId(@Param("customerId") Long customerId);
    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.seller JOIN FETCH o.customer LEFT JOIN FETCH o.promoCode LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product JOIN FETCH i.product.seller JOIN FETCH i.product.category WHERE o.seller.id = :sellerId ORDER BY o.createdAt DESC")
    List<Order> findDetailedBySellerId(@Param("sellerId") Long sellerId);
    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.seller JOIN FETCH o.customer LEFT JOIN FETCH o.promoCode LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product JOIN FETCH i.product.seller JOIN FETCH i.product.category WHERE o.id = :id")
    Optional<Order> findDetailedById(@Param("id") Long id);
}
