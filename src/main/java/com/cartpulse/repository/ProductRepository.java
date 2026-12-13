package com.cartpulse.repository;
import com.cartpulse.model.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByName(String name);
    java.util.Optional<Product> findByName(String name);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.category JOIN FETCH p.seller WHERE p.active = true")
    List<Product> findAllDetailed();
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.seller WHERE p.id = :id")
    Optional<Product> findDetailedById(@Param("id") Long id);
    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.category JOIN FETCH p.seller WHERE p.seller.id = :sellerId ORDER BY p.createdAt DESC")
    List<Product> findAllBySellerId(@Param("sellerId") Long sellerId);
}
