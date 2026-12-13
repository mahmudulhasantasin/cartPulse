package com.cartpulse.service;
import lombok.RequiredArgsConstructor;
import com.cartpulse.model.*;
import com.cartpulse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final CategoryRepository cats;
    private final ProductRepository products;
    private final CartRepository carts;
    private final PromoCodeRepository promos;
    private final PasswordEncoder encoder;
    @Override
    @Transactional
    public void run(String... args) {
        User customer = getOrCreateUser("Tasin Ahmed", "customer@cartpulse.dev", "customer123", Role.CUSTOMER);
        if (carts.findByCustomerId(customer.getId()).isEmpty()) carts.save(new Cart(customer));
        getOrCreateUser("Platform Admin", "admin@cartpulse.dev", "admin123", Role.ADMIN);
        User s1 = getOrCreateUser("TechCraft Studio", "seller@cartpulse.dev", "seller123", Role.SELLER); User s2 = getOrCreateUser("Nordic Desk Co.", "nordic@cartpulse.dev", "seller123", Role.SELLER);
        Category elec = getOrCreateCategory("Electronics", "electronics");
        Category work = getOrCreateCategory("Workspace & Desk", "workspace");
        Category audio = getOrCreateCategory("Audio & Gear", "audio"); Category books = getOrCreateCategory("Books & Learning", "books");
        Category acc = getOrCreateCategory("Accessories", "accessories");
        seedPromo("WELCOME10", DiscountType.PERCENT, "10.00", "30.00", 500); seedPromo("SAVE15", DiscountType.FIXED, "15.00", "100.00", 200);
        List<Product> catalog = List.of(
            build(s1, work, "Keychron K2 Wireless Mechanical Keyboard", "Compact 75% mechanical keyboard, Bluetooth 5.1, aluminum frame.", "89.99", 18, 5),
            build(s1, work, "Logitech MX Master 3S Wireless Mouse", "8K DPI tracking, quiet clicks, USB-C charging.", "99.99", 15, 4),
            build(s2, work, "Autonomous ErgoChair Pro Office Chair", "Ergonomic mesh chair with lumbar support.", "499.00", 8, 2),
            build(s1, audio, "Sony WH-1000XM5 Noise Cancelling Headphones", "Industry-leading ANC, 30-hour battery, multipoint.", "329.00", 4, 5),
            build(s1, audio, "Apple AirPods Pro (2nd Generation)", "ANC, adaptive audio, MagSafe USB-C case.", "249.00", 14, 4),
            build(s2, audio, "Marshall Stanmore III Bluetooth Speaker", "Iconic vintage home speaker, rich room-filling sound.", "379.99", 7, 2),
            build(s1, elec, "USB-C 8-in-1 4K Multiport Hub", "4K HDMI, 100W PD, Gigabit Ethernet, SD reader.", "54.00", 8, 5),
            build(s1, elec, "Raspberry Pi 5 Starter Kit (8GB RAM)", "Quad-core starter kit with cooler and 64GB microSD.", "129.99", 12, 3),
            build(s2, books, "Clean Code: Handbook of Agile Software Craftsmanship", "Robert C. Martin on readable code craftsmanship.", "42.00", 20, 5),
            build(s1, books, "System Design Interview by Alex Xu", "Practical system design interview guide.", "36.00", 25, 5),
            build(s1, acc, "Peak Design Everyday Tech Pouch (Charcoal)", "Origami pocket organizer for cables and accessories.", "64.95", 14, 4),
            build(s2, acc, "Spigen ArcField 15W Qi Wireless Charging Pad", "Ultra-slim aluminum fast wireless charger.", "29.99", 30, 5));
        for (Product p : catalog) if (!products.existsByName(p.getName())) products.save(p);
    }
    private User getOrCreateUser(String name, String email, String raw, Role role) {
        return users.findByEmailIgnoreCase(email).orElseGet(() -> users.save(new User(name, email, encoder.encode(raw), role)));
    }
    private Category getOrCreateCategory(String name, String slug) {
        return cats.findBySlug(slug).orElseGet(() -> cats.save(new Category(name, slug, "")));
    }
    private void seedPromo(String code, DiscountType type, String value, String min, int maxUses) {
        if (promos.existsByCodeIgnoreCase(code)) return;
        PromoCode p = new PromoCode();
        p.setCode(code); p.setDiscountType(type); p.setDiscountValue(new BigDecimal(value));
        p.setMinOrderAmount(new BigDecimal(min)); p.setMaxUses(maxUses); p.setExpiresAt(LocalDate.now().plusYears(1));
        promos.save(p);
    }
    private Product build(User seller, Category cat, String name, String desc, String price, int stock, int threshold) {
        Product p = new Product();
        p.setSeller(seller); p.setCategory(cat); p.setName(name); p.setDescription(desc);
        p.setPrice(new BigDecimal(price)); p.setStockQuantity(stock); p.setLowStockThreshold(threshold);
        p.setImageUrl("https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?auto=format&fit=crop&w=800&q=80");
        return p;
    }
}
