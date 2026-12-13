package com.cartpulse.dto;
import com.cartpulse.model.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
public final class ApiDtos {
public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120, message = "Full name must be 2 to 120 characters")         String fullName,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")         String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters")         String password,
        Role role
) {}
public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")         String email,
        @NotBlank(message = "Password is required")         String password
) {}
public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        boolean active
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isActive());
    }
}
public record AuthResponse(
        String token,
        UserResponse user
) {}
public record ProductRequest(
        @NotBlank(message = "Product name is required")
        @Size(min = 3, max = 160, message = "Product name must be 3 to 160 characters")         String name,
        @NotNull(message = "Category is required")         Long categoryId,
        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 4000, message = "Description must be at least 10 characters")         String description,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")         BigDecimal price,
        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")         Integer stockQuantity,
        @Min(value = 1, message = "Low-stock threshold must be at least 1")         Integer lowStockThreshold,
        @Size(max = 500, message = "Image URL is too long")         String imageUrl
) {}
public record AddToCartRequest(
        @NotNull(message = "Product ID is required")         Long productId,
        @Min(value = 1, message = "Quantity must be at least 1")         int quantity
) {}
public record UpdateCartItemRequest(
        @Min(value = 0, message = "Quantity cannot be negative")         int quantity
) {}
public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        String imageUrl,
        Long sellerId,
        String sellerName,
        BigDecimal unitPrice,
        int quantity,
        int availableStock,
        BigDecimal lineTotal
) {}
public record CartResponse(
        List<CartItemResponse> items,
        BigDecimal subtotal,
        int totalItems
) {}
public record CheckoutRequest(
        @NotBlank(message = "Shipping address is required")
        @Size(min = 10, max = 500, message = "Please enter a complete shipping address (min 10 characters)")
        String shippingAddress,
        @NotBlank(message = "Payment method is required")         String paymentMethod,
        String promoCode
) {}
public record UpdateOrderStatusRequest(
        @NotNull(message = "Next order status is required")         OrderStatus status
) {}
public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(min = 2, max = 80, message = "Category name must be 2 to 80 characters")         String name,
        String description
) {}
public record CategoryResponse(Long id, String name, String slug, String description) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getDescription());
    }
}
}
