package com.cartpulse.controller;
import com.cartpulse.dto.ApiDtos.*;
import com.cartpulse.dto.PageResponse;
import com.cartpulse.security.CustomUserDetails;
import com.cartpulse.service.*;
import com.cartpulse.model.Order;
import com.cartpulse.model.Product;
import com.cartpulse.model.Role;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import com.cartpulse.security.JwtTokenProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
@RestController
@RequiredArgsConstructor
public class ShopController {
    private final ShopService shopService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
@GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "CartPulse API");
    }
    @GetMapping("/api/categories")
    public List<CategoryResponse> getCategories() {
        return shopService.listCategories();
    }
    @GetMapping("/api/products")
    public PageResponse<Product> getProducts( @RequestParam(required = false) String q, @RequestParam(required = false) Long categoryId, @RequestParam(required = false) BigDecimal minPrice, @RequestParam(required = false) BigDecimal maxPrice, @RequestParam(required = false) BigDecimal minRating, @RequestParam(defaultValue = "false") boolean inStockOnly, @RequestParam(defaultValue = "featured") String sort, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "6") int size ) {
        return PageResponse.from( shopService.searchCatalog(q, categoryId, minPrice, maxPrice, minRating, inStockOnly, sort, page, size) );
    }
    @GetMapping("/api/products/{id}")
    public Product getProduct(@PathVariable Long id) {
        return shopService.getProduct(id);
    }
@GetMapping("/api/cart")
    public CartResponse getCart(@AuthenticationPrincipal CustomUserDetails principal) {
        return shopService.getCart(principal.getId());
    }
    @PostMapping("/api/cart/items")
    public CartResponse addItem( @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody AddToCartRequest request ) {
        return shopService.addItem(principal.getId(), request);
    }
    @PutMapping("/api/cart/items/{productId}")
    public CartResponse updateItem( @AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long productId, @Valid @RequestBody UpdateCartItemRequest request ) {
        return shopService.updateQuantity(principal.getId(), productId, request.quantity());
    }
    @DeleteMapping("/api/cart/items/{productId}")
    public CartResponse removeItem( @AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long productId ) {
        return shopService.updateQuantity(principal.getId(), productId, 0);
    }
    @DeleteMapping("/api/cart")
    public CartResponse clearCart(@AuthenticationPrincipal CustomUserDetails principal) {
        return shopService.clearCart(principal.getId());
    }
@GetMapping("/api/orders")
    public List<Order> myOrders(@AuthenticationPrincipal CustomUserDetails principal) {
        return shopService.getCustomerOrders(principal.getId());
    }
    @PostMapping("/api/orders/checkout")
    public ResponseEntity<List<Order>> checkout( @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody CheckoutRequest request ) {
        List<Order> orders = shopService.checkout(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(orders);
    }
    @PostMapping("/api/orders/{orderId}/cancel")
    public Order cancelOrder( @AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long orderId ) {
        return shopService.cancelOrder(orderId, principal.getId());
    }
    @GetMapping("/api/seller/products")
    public List<Product> listProducts(@AuthenticationPrincipal CustomUserDetails principal) {
        return shopService.getSellerProducts(principal.getId());
    }
    @PostMapping("/api/seller/products")
    public ResponseEntity<Product> createProduct( @AuthenticationPrincipal CustomUserDetails principal, @Valid @RequestBody ProductRequest request ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shopService.createProduct(principal.getId(), request));
    }
    @PutMapping("/api/seller/products/{id}")
    public Product updateProduct( @AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long id, @Valid @RequestBody ProductRequest request ) {
        return shopService.updateProduct(id, principal.getId(), isAdmin(principal), request);
    }
    @GetMapping("/api/seller/orders")
    public List<Order> listOrders(@AuthenticationPrincipal CustomUserDetails principal) {
        return shopService.getSellerOrders(principal.getId());
    }
    @PatchMapping("/api/seller/orders/{id}/status")
    public Order advanceStatus( @AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request ) {
        return shopService.advanceStatus(id, principal.getId(), isAdmin(principal), request.status());
    }
    private boolean isAdmin(CustomUserDetails principal) {
        return principal.getUser().getRole() == Role.ADMIN;
    }
    @PostMapping("/api/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = shopService.register(request);
        String token = jwtTokenProvider.generateToken(created.id(), created.email(), created.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, created));
    }
    @PostMapping("/api/auth/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate( new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()) );
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
        UserResponse user = UserResponse.from(principal.getUser());
        String token = jwtTokenProvider.generateToken(user.id(), user.email(), user.role());
        return ResponseEntity.ok(new AuthResponse(token, user));
    }
    @PostMapping("/api/auth/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }
    @GetMapping("/api/auth/me")
    public ResponseEntity<Map<String, Object>> currentUser(@AuthenticationPrincipal CustomUserDetails principal) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (principal == null) {
            body.put("authenticated", false);
            body.put("user", null);
        } else {
            body.put("authenticated", true);
            body.put("user", UserResponse.from(shopService.getUserOrThrow(principal.getId())));
        }
        return ResponseEntity.ok(body);
    }
}
