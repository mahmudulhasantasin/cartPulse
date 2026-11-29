package com.cartpulse.service;

import com.cartpulse.model.*;
import com.cartpulse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds initial catalog, demo accounts, and promo codes only on an empty database.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CartRepository cartRepository,
            PromoCodeRepository promoCodeRepository,
            InventoryLogRepository inventoryLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.promoCodeRepository = promoCodeRepository;
        this.inventoryLogRepository = inventoryLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User seller1;
        User seller2;
        Category electronics;
        Category workspace;
        Category audio;
        Category books;
        Category accessories;

        if (userRepository.count() == 0) {
            User customer = userRepository.save(new User(
                    "Tasin Ahmed",
                    "customer@cartpulse.dev",
                    passwordEncoder.encode("customer123"),
                    Role.CUSTOMER
            ));
            cartRepository.save(new Cart(customer));

            seller1 = userRepository.save(new User(
                    "TechCraft Studio",
                    "seller@cartpulse.dev",
                    passwordEncoder.encode("seller123"),
                    Role.SELLER
            ));
            seller2 = userRepository.save(new User(
                    "Nordic Desk Co.",
                    "nordic@cartpulse.dev",
                    passwordEncoder.encode("seller123"),
                    Role.SELLER
            ));
            userRepository.save(new User(
                    "Platform Admin",
                    "admin@cartpulse.dev",
                    passwordEncoder.encode("admin123"),
                    Role.ADMIN
            ));

            electronics = categoryRepository.save(new Category("Electronics", "electronics", "Hubs, adapters, and smart devices"));
            workspace = categoryRepository.save(new Category("Workspace & Desk", "workspace", "Keyboards, stands, and ergonomics"));
            audio = categoryRepository.save(new Category("Audio & Gear", "audio", "Headphones and studio accessories"));
            books = categoryRepository.save(new Category("Books & Learning", "books", "Engineering and CS literature"));
            accessories = categoryRepository.save(new Category("Accessories", "accessories", "Desk mats and everyday carry"));

            PromoCode welcome = new PromoCode();
            welcome.setCode("WELCOME10");
            welcome.setDiscountType(DiscountType.PERCENT);
            welcome.setDiscountValue(new BigDecimal("10.00"));
            welcome.setMinOrderAmount(new BigDecimal("30.00"));
            welcome.setMaxUses(500);
            welcome.setExpiresAt(LocalDate.now().plusYears(1));
            promoCodeRepository.save(welcome);

            PromoCode save15 = new PromoCode();
            save15.setCode("SAVE15");
            save15.setDiscountType(DiscountType.FIXED);
            save15.setDiscountValue(new BigDecimal("15.00"));
            save15.setMinOrderAmount(new BigDecimal("100.00"));
            save15.setMaxUses(200);
            save15.setExpiresAt(LocalDate.now().plusYears(1));
            promoCodeRepository.save(save15);
        } else {
            seller1 = userRepository.findByEmailIgnoreCase("seller@cartpulse.dev").orElse(null);
            seller2 = userRepository.findByEmailIgnoreCase("nordic@cartpulse.dev").orElse(seller1);
            electronics = categoryRepository.findBySlug("electronics").orElse(null);
            workspace = categoryRepository.findBySlug("workspace").orElse(null);
            audio = categoryRepository.findBySlug("audio").orElse(null);
            books = categoryRepository.findBySlug("books").orElse(null);
            accessories = categoryRepository.findBySlug("accessories").orElse(null);
        }

        if (seller1 == null || electronics == null) {
            return;
        }

        List<Product> catalog = List.of(
                buildProduct(seller1, workspace, "Keychron K2 Wireless Mechanical Keyboard",
                        "Compact 75% tactile mechanical keyboard with dual Bluetooth 5.1 & USB-C connectivity, aluminum frame, and white LED backlight.",
                        "89.99", 18, 5, "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Sony WH-1000XM5 Noise Cancelling Headphones",
                        "Industry-leading active noise cancellation, 30-hour battery life, multipoint connection, and crystal-clear call quality.",
                        "329.00", 4, 5, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, workspace, "ErgoLift Aluminum Laptop Stand",
                        "CNC-machined anodized aluminum stand elevating laptops up to 17 inches for healthier posture and better airflow.",
                        "44.50", 27, 6, "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, books, "Designing Data-Intensive Applications (Paperback)",
                        "Essential distributed systems and database architecture reference by Martin Kleppmann for software engineers and CS students.",
                        "38.00", 12, 5, "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, electronics, "USB-C 8-in-1 4K Multiport Hub",
                        "4K HDMI 60Hz, 100W PD pass-through charging, Gigabit Ethernet, SD/TF card reader, and dual USB 3.2 ports.",
                        "54.00", 8, 5, "https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, accessories, "Minimalist Wool Felt Desk Mat",
                        "Soft merino-blend felt desk pad (900x400mm) with anti-slip backing to organize keyboard, mouse, and notebook.",
                        "26.00", 3, 5, "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, workspace, "Logitech MX Master 3S Wireless Performance Mouse",
                        "Ultra-fast MagSpeed electromagnetic scrolling, 8K DPI tracking on glass, and quiet acoustic clicks.",
                        "99.99", 15, 4, "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, electronics, "Dell UltraSharp 27\" 4K UHD USB-C Hub Monitor",
                        "IPS Black technology display with 99% sRGB coverage, 90W USB-C power delivery, and ultra-thin infinity edge bezels.",
                        "489.00", 7, 3, "https://images.unsplash.com/photo-1547658719-da2b51169166?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Apple AirPods Pro (2nd Generation, MagSafe USB-C)",
                        "Active Noise Cancellation, Adaptive Audio, Conversation Awareness, Transparency mode, and up to 30 hours of listening time.",
                        "249.00", 14, 4, "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, books, "Clean Code: Handbook of Agile Software Craftsmanship",
                        "Legendary software engineering handbook by Robert C. Martin on principles and patterns of writing readable code.",
                        "42.00", 20, 5, "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, electronics, "Anker 737 Power Bank (PowerCore 24K 140W)",
                        "Two-way fast charging with ultra-clear smart digital display, 140W maximum output, and 24,000mAh capacity.",
                        "119.99", 11, 3, "https://images.unsplash.com/photo-1609592424364-75eb9a8f2762?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, workspace, "Elgato Stream Deck MK.2 (15 LCD Studio Keys)",
                        "Customizable LCD keys to trigger app macros, control OBS audio, launch media, and streamline daily productivity.",
                        "149.99", 9, 3, "https://images.unsplash.com/photo-1598488035139-bdbb2231ce04?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Shure SM7B Cardioid Dynamic Vocal Microphone",
                        "Legendary studio broadcast microphone delivering flat, smooth, wide-range frequency response for voice and podcasting.",
                        "399.00", 6, 2, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, accessories, "Handcrafted Leather Cable Organizer Set",
                        "Set of 5 premium full-grain leather cord keepers with snap buttons to keep charger cables and desk wires neat.",
                        "18.50", 25, 5, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?auto=format&fit=crop&w=800&q=80")
        );

        for (Product p : catalog) {
            if (!productRepository.existsByName(p.getName())) {
                Product saved = productRepository.save(p);
                inventoryLogRepository.save(new InventoryLog(saved, saved.getStockQuantity(), InventoryReason.INITIAL, null));
            }
        }
    }

    private Product buildProduct(
            User seller,
            Category category,
            String name,
            String desc,
            String price,
            int stock,
            int threshold,
            String img
    ) {
        Product p = new Product();
        p.setSeller(seller);
        p.setCategory(category);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(stock);
        p.setLowStockThreshold(threshold);
        p.setImageUrl(img);
        return p;
    }
}
