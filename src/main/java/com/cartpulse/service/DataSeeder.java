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
            build(s1, work, "Keychron K2 Wireless Mechanical Keyboard", "Compact 75% mechanical keyboard, Bluetooth 5.1, aluminum frame.", "89.99", 18, 5, "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"),
            build(s1, work, "Logitech MX Master 3S Wireless Performance Mouse", "8K DPI tracking, quiet clicks, USB-C charging.", "99.99", 15, 4, "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?auto=format&fit=crop&w=800&q=80"),
            build(s2, work, "Autonomous ErgoChair Pro Ergonomic Office Chair", "Ergonomic mesh chair with lumbar support.", "499.00", 8, 2, "https://images.unsplash.com/photo-1506439773649-6e0eb8cfb237?auto=format&fit=crop&w=800&q=80"),
            build(s1, audio, "Sony WH-1000XM5 Noise Cancelling Headphones", "Industry-leading ANC, 30-hour battery, multipoint.", "329.00", 4, 5, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80"),
            build(s1, audio, "Apple AirPods Pro (2nd Generation, MagSafe USB-C)", "ANC, adaptive audio, MagSafe USB-C case.", "249.00", 14, 4, "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?auto=format&fit=crop&w=800&q=80"),
            build(s2, audio, "Marshall Stanmore III Bluetooth Home Speaker", "Iconic vintage home speaker, rich room-filling sound.", "379.99", 7, 2, "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=800&q=80"),
            build(s1, elec, "USB-C 8-in-1 4K Multiport Hub", "4K HDMI, 100W PD, Gigabit Ethernet, SD reader.", "54.00", 8, 5, "https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=800&q=80"),
            build(s1, elec, "Raspberry Pi 5 Starter Kit (8GB RAM)", "Quad-core starter kit with cooler and 64GB microSD.", "129.99", 12, 3, "https://images.unsplash.com/photo-1629654297299-2b65d56bd16b?auto=format&fit=crop&w=800&q=80"),
            build(s2, books, "Clean Code: Handbook of Agile Software Craftsmanship", "Robert C. Martin on readable code craftsmanship.", "42.00", 20, 5, "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=800&q=80"),
            build(s1, books, "System Design Interview \u2013 An Insider's Guide by Alex Xu", "Practical system design interview guide.", "36.00", 25, 5, "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80"),
            build(s1, acc, "Peak Design Everyday Tech Pouch (Charcoal)", "Origami pocket organizer for cables and accessories.", "64.95", 14, 4, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80"),
            build(s2, acc, "Spigen ArcField 15W Qi Fast Wireless Charging Pad", "Ultra-slim aluminum fast wireless charger.", "29.99", 30, 5, "https://images.unsplash.com/photo-1586953208448-b95a79798f07?auto=format&fit=crop&w=800&q=80"));
        for (Product p : catalog) {
            if (!products.existsByName(p.getName())) products.save(p);
            else { Product e = products.findByName(p.getName()).orElseThrow(); if (!p.getImageUrl().equals(e.getImageUrl())) { e.setImageUrl(p.getImageUrl()); products.save(e); } }
        }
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
    private Product build(User seller, Category cat, String name, String desc, String price, int stock, int threshold, String img) {
        Product p = new Product();
        p.setSeller(seller); p.setCategory(cat); p.setName(name); p.setDescription(desc);
        p.setPrice(new BigDecimal(price)); p.setStockQuantity(stock); p.setLowStockThreshold(threshold);
        p.setImageUrl(img);
        return p;
    }
}
