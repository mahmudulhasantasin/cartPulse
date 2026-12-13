package com.cartpulse.service;
import com.cartpulse.dto.ApiDtos.*;
import com.cartpulse.exception.ApiExceptions.*;
import com.cartpulse.model.*;
import com.cartpulse.repository.*;
import com.cartpulse.discount.DiscountStrategy;
import com.cartpulse.discount.DiscountStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
@Service
@RequiredArgsConstructor
public class ShopService {
    public java.util.List<CategoryResponse> listCategories() { return categoryRepository.findAll(Sort.by("name")).stream().map(CategoryResponse::from).toList(); }
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final DiscountStrategyFactory strategyFactory;
    public PromoCode validatePromo(String rawCode, BigDecimal subtotal) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new BadRequestException("Please enter a promo code.");
        }
        PromoCode promo = promoCodeRepository.findByCodeIgnoreCase(rawCode.trim())
                .orElseThrow(() -> new BadRequestException("Invalid promo code."));
        if (!promo.isActive()) {
            throw new BadRequestException("This promo code is currently disabled.");
        }
        if (promo.getExpiresAt().isBefore(LocalDate.now())) {
            throw new BadRequestException("This promo code has expired.");
        }
        if (promo.getUsedCount() >= promo.getMaxUses()) {
            throw new BadRequestException("This promo code has reached its maximum usage limit.");
        }
        if (subtotal.compareTo(promo.getMinOrderAmount()) < 0) {
            throw new BadRequestException(
                    String.format("Minimum order amount of $%s required for %s.",
                            promo.getMinOrderAmount().toPlainString(), promo.getCode())
            );
        }
        return promo;
    }
    public BigDecimal calculateDiscountAmount(PromoCode promo, BigDecimal subtotal) {
        DiscountStrategy strategy = strategyFactory.getStrategy(promo.getDiscountType());
        return strategy.calculateDiscount(subtotal, promo.getDiscountValue());
    }
    @Transactional
    public CartResponse getCart(Long customerId) {
        Cart cart = loadOrCreateDetailedCart(customerId);
        return toResponse(cart);
    }
    @Transactional
    public CartResponse addItem(Long customerId, AddToCartRequest req) {
        Product product = productRepository.findDetailedById(req.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!product.isActive()) {
            throw new BadRequestException("This product is no longer available.");
        }
        if (product.getStockQuantity() <= 0) {
            throw new ConflictException("This product is currently out of stock.");
        }
        Cart cart = loadOrCreateDetailedCart(customerId);
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);
        int desiredQty = (existing != null ? existing.getQuantity() : 0) + req.quantity();
        if (desiredQty > product.getStockQuantity()) {
            throw new ConflictException("Only " + product.getStockQuantity() + " units available in stock.");
        }
        if (existing != null) {
            existing.setQuantity(desiredQty);
        } else {
            cart.getItems().add(new CartItem(cart, product, desiredQty));
        }
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return toResponse(loadOrCreateDetailedCart(customerId));
    }
    @Transactional
    public CartResponse updateQuantity(Long customerId, Long productId, int quantity) {
        Cart cart = loadOrCreateDetailedCart(customerId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item is not in your cart."));
        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            if (quantity > item.getProduct().getStockQuantity()) {
                throw new ConflictException("Only " + item.getProduct().getStockQuantity() + " units available in stock.");
            }
            item.setQuantity(quantity);
        }
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return toResponse(loadOrCreateDetailedCart(customerId));
    }
    @Transactional
    public CartResponse clearCart(Long customerId) {
        Cart cart = loadOrCreateDetailedCart(customerId);
        cart.getItems().clear();
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return toResponse(cart);
    }
    private Cart loadOrCreateDetailedCart(Long customerId) {
        return cartRepository.findDetailedByCustomerId(customerId)
                .orElseGet(() -> {
                    User customer = userRepository.findById(customerId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
                    return cartRepository.save(new Cart(customer));
                });
    }
    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> itemDtos = cart.getItems().stream()
                .map(i -> {
                    Product p = i.getProduct();
                    BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
                    return new CartItemResponse(
                            i.getId(),
                            p.getId(),
                            p.getName(),
                            p.getImageUrl(),
                            p.getSeller().getId(),
                            p.getSeller().getFullName(),
                            p.getPrice(),
                            i.getQuantity(),
                            p.getStockQuantity(),
                            lineTotal
                    );
                })
                .toList();
        BigDecimal subtotal = itemDtos.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalItems = itemDtos.stream()
                .mapToInt(CartItemResponse::quantity)
                .sum();
        return new CartResponse(itemDtos, subtotal, totalItems);
    }
    @Transactional
    public List<Order> checkout(Long customerId, CheckoutRequest req) {
        Cart cart = cartRepository.findDetailedByCustomerId(customerId)
                .orElseThrow(() -> new BadRequestException("Your cart is empty."));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Add at least one item before checking out.");
        }
        List<CartItem> sortedItems = cart.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getProduct().getId()))
                .toList();
        Map<Long, Product> lockedProducts = new HashMap<>();
        for (CartItem item : sortedItems) {
            Product locked = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            if (!locked.isActive()) {
                throw new BadRequestException("Product '" + locked.getName() + "' is no longer available.");
            }
            if (locked.getStockQuantity() < item.getQuantity()) {
                throw new ConflictException(
                        String.format("Insufficient stock for '%s'. Available: %d, Requested: %d.",
                                locked.getName(), locked.getStockQuantity(), item.getQuantity())
                );
            }
            lockedProducts.put(locked.getId(), locked);
        }
        Map<Long, List<CartItem>> bySeller = new LinkedHashMap<>();
        BigDecimal overallSubtotal = BigDecimal.ZERO;
        for (CartItem item : sortedItems) {
            Product p = lockedProducts.get(item.getProduct().getId());
            overallSubtotal = overallSubtotal.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            bySeller.computeIfAbsent(p.getSeller().getId(), k -> new ArrayList<>()).add(item);
        }
        PromoCode promo = null;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        if (req.promoCode() != null && !req.promoCode().isBlank()) {
            promo = validatePromo(req.promoCode(), overallSubtotal);
            totalDiscount = calculateDiscountAmount(promo, overallSubtotal);
            promo.setUsedCount(promo.getUsedCount() + 1);
            promoCodeRepository.save(promo);
        }
        List<Order> createdOrders = new ArrayList<>();
        BigDecimal remainingDiscount = totalDiscount;
        int groupIdx = 0;
        int totalGroups = bySeller.size();
        for (List<CartItem> sellerItems : bySeller.values()) {
            groupIdx++;
            Product firstProduct = lockedProducts.get(sellerItems.getFirst().getProduct().getId());
            User seller = firstProduct.getSeller();
            Order order = new Order();
            order.setOrderNumber(generateOrderNumber());
            order.setCustomer(cart.getCustomer());
            order.setSeller(seller);
            order.setPromoCode(promo);
            order.setStatus(OrderStatus.PENDING);
            order.setShippingAddress(req.shippingAddress().trim());
            order.setPaymentMethod(req.paymentMethod().trim());
            BigDecimal sellerSubtotal = BigDecimal.ZERO;
            for (CartItem ci : sellerItems) {
                Product p = lockedProducts.get(ci.getProduct().getId());
                BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
                sellerSubtotal = sellerSubtotal.add(lineTotal);
                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setProduct(p);
                oi.setProductNameSnapshot(p.getName());
                oi.setUnitPriceSnapshot(p.getPrice());
                oi.setQuantity(ci.getQuantity());
                oi.setLineTotal(lineTotal);
                order.getItems().add(oi);
            }
            BigDecimal sellerDiscount;
            if (totalDiscount.compareTo(BigDecimal.ZERO) == 0 || overallSubtotal.compareTo(BigDecimal.ZERO) == 0) {
                sellerDiscount = BigDecimal.ZERO;
            } else if (groupIdx == totalGroups) {
                sellerDiscount = remainingDiscount;
            } else {
                sellerDiscount = totalDiscount.multiply(sellerSubtotal)
                        .divide(overallSubtotal, 2, RoundingMode.HALF_UP)
                        .min(remainingDiscount);
                remainingDiscount = remainingDiscount.subtract(sellerDiscount);
            }
            order.setSubtotalAmount(sellerSubtotal);
            order.setDiscountAmount(sellerDiscount);
            order.setTotalAmount(sellerSubtotal.subtract(sellerDiscount).max(BigDecimal.ZERO));
            Order savedOrder = orderRepository.save(order);
            createdOrders.add(savedOrder);
            for (CartItem ci : sellerItems) {
                Product p = lockedProducts.get(ci.getProduct().getId());
                p.setStockQuantity(p.getStockQuantity() - ci.getQuantity());
                productRepository.save(p);
                            }
        }
        cart.getItems().clear();
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return createdOrders;
    }
    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findDetailedByCustomerId(customerId);
    }
    @Transactional(readOnly = true)
    public List<Order> getSellerOrders(Long sellerId) {
        return orderRepository.findDetailedBySellerId(sellerId);
    }
    @Transactional
    public Order cancelOrder(Long orderId, Long customerId) {
        Order order = orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenActionException("You can only cancel your own orders.");
        }
        if (!order.getStatus().isCancellable()) {
            throw new ConflictException("Order cannot be cancelled once it is " + order.getStatus() + ".");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        List<OrderItem> sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getProduct().getId()))
                .toList();
        for (OrderItem item : sortedItems) {
            Product locked = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            locked.setStockQuantity(locked.getStockQuantity() + item.getQuantity());
            productRepository.save(locked);
                    }
        return orderRepository.save(order);
    }
    @Transactional
    public Order advanceStatus(Long orderId, Long sellerId, boolean isAdmin, OrderStatus nextStatus) {
        Order order = orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (!isAdmin && !order.getSeller().getId().equals(sellerId)) {
            throw new ForbiddenActionException("You can only update orders belonging to your store.");
        }
        if (nextStatus == OrderStatus.CANCELLED) {
            throw new BadRequestException("Sellers cannot cancel orders via workflow progression.");
        }
        if (!order.getStatus().canTransitionTo(nextStatus)) {
            throw new ConflictException(
                    "Invalid status transition from " + order.getStatus() + " to " + nextStatus + "."
            );
        }
        order.setStatus(nextStatus);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }
    private String generateOrderNumber() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "CP-" + LocalDateTime.now().getYear() + "-" + suffix;
    }
    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        Role assignedRole = (req.role() == Role.SELLER) ? Role.SELLER : Role.CUSTOMER;
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be self-registered.");
        }
        User user = new User(
                req.fullName().trim(),
                email,
                passwordEncoder.encode(req.password()),
                assignedRole
        );
        User saved = userRepository.save(user);
        if (assignedRole == Role.CUSTOMER) {
            cartRepository.save(new Cart(saved));
        }
        return UserResponse.from(saved);
    }
    public User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }    private static final String DEFAULT_PRODUCT_IMAGE =
            "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?auto=format&fit=crop&w=800&q=80";
    @Transactional(readOnly = true)
    public Page<Product> searchCatalog(String query, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, BigDecimal minRating, boolean inStockOnly, String sortKey, int page, int size) {
        var stream = productRepository.findAllDetailed().stream().filter(Product::isActive);
        if (query != null && !query.isBlank()) { String q = query.trim().toLowerCase(); stream = stream.filter(p -> p.getName().toLowerCase().contains(q) || p.getDescription().toLowerCase().contains(q)); }
        if (categoryId != null) stream = stream.filter(p -> p.getCategory().getId().equals(categoryId));
        if (minPrice != null) stream = stream.filter(p -> p.getPrice().compareTo(minPrice) >= 0);
        if (maxPrice != null) stream = stream.filter(p -> p.getPrice().compareTo(maxPrice) <= 0);
        if (minRating != null && minRating.compareTo(BigDecimal.ZERO) > 0) stream = stream.filter(p -> p.getAvgRating().compareTo(minRating) >= 0);
        if (inStockOnly) stream = stream.filter(p -> p.getStockQuantity() > 0);
        Comparator<Product> cmp = switch (sortKey == null ? "featured" : sortKey) {
            case "price-asc" -> Comparator.comparing(Product::getPrice);
            case "price-desc" -> Comparator.comparing(Product::getPrice).reversed();
            case "rating-desc" -> Comparator.comparing(Product::getAvgRating).thenComparing(Product::getReviewCount).reversed();
            default -> Comparator.comparing(Product::getCreatedAt).reversed();
        };
        List<Product> all = stream.sorted(cmp).toList();
        int pg = Math.max(0, page), sz = Math.min(48, Math.max(1, size));
        int from = Math.min(pg * sz, all.size()), to = Math.min(from + sz, all.size());
        return new org.springframework.data.domain.PageImpl<>(all.subList(from, to), org.springframework.data.domain.PageRequest.of(pg, sz), all.size());
    }
    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        Product product = productRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        return product;
    }
    @Transactional(readOnly = true)
    public List<Product> getSellerProducts(Long sellerId) {
        return productRepository.findAllBySellerId(sellerId);
    }
    @Transactional
    public Product createProduct(Long sellerId, ProductRequest req) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found."));
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        Product product = new Product();
        product.setSeller(seller);
        product.setCategory(category);
        product.setName(req.name().trim());
        product.setDescription(req.description().trim());
        product.setPrice(req.price());
        product.setStockQuantity(req.stockQuantity());
        product.setLowStockThreshold(req.lowStockThreshold() != null ? req.lowStockThreshold() : 5);
        product.setImageUrl(req.imageUrl() != null && !req.imageUrl().isBlank()
                ? req.imageUrl().trim()
                : DEFAULT_PRODUCT_IMAGE);
        Product saved = productRepository.save(product);
        if (saved.getStockQuantity() > 0) {
        }
        return saved;
    }
    @Transactional
    public Product updateProduct(Long productId, Long actorId, boolean isAdmin, ProductRequest req) {
        Product product = productRepository.findDetailedById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, actorId, isAdmin);
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        int previousStock = product.getStockQuantity();
        int newStock = req.stockQuantity();
        product.setCategory(category);
        product.setName(req.name().trim());
        product.setDescription(req.description().trim());
        product.setPrice(req.price());
        product.setStockQuantity(newStock);
        if (req.lowStockThreshold() != null) {
            product.setLowStockThreshold(req.lowStockThreshold());
        }
        if (req.imageUrl() != null && !req.imageUrl().isBlank()) {
            product.setImageUrl(req.imageUrl().trim());
        }
        Product saved = productRepository.save(product);
        if (newStock != previousStock) {
        }
        return saved;
    }
    private void verifyOwnership(Product product, Long actorId, boolean isAdmin) {
        if (!isAdmin && !product.getSeller().getId().equals(actorId)) {
            throw new ForbiddenActionException("You can only manage your own products.");
        }
    }
}
