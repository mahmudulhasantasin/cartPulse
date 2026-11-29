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
 * Seeds initial demo accounts, categories, promo codes, and a rich catalog of 30+ products.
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
        // Ensure default customer and admin exist
        if (userRepository.findByEmailIgnoreCase("customer@cartpulse.dev").isEmpty()) {
            User customer = userRepository.save(new User(
                    "Tasin Ahmed",
                    "customer@cartpulse.dev",
                    passwordEncoder.encode("customer123"),
                    Role.CUSTOMER
            ));
            cartRepository.save(new Cart(customer));
        }

        if (userRepository.findByEmailIgnoreCase("admin@cartpulse.dev").isEmpty()) {
            userRepository.save(new User(
                    "Platform Admin",
                    "admin@cartpulse.dev",
                    passwordEncoder.encode("admin123"),
                    Role.ADMIN
            ));
        }

        // Ensure sellers and categories exist
        User seller1 = getOrCreateSeller("TechCraft Studio", "seller@cartpulse.dev");
        User seller2 = getOrCreateSeller("Nordic Desk Co.", "nordic@cartpulse.dev");

        Category electronics = getOrCreateCategory("Electronics", "electronics", "Hubs, monitors, and smart devices");
        Category workspace = getOrCreateCategory("Workspace & Desk", "workspace", "Keyboards, mice, stands, and ergonomics");
        Category audio = getOrCreateCategory("Audio & Gear", "audio", "Headphones, speakers, and studio microphones");
        Category books = getOrCreateCategory("Books & Learning", "books", "Engineering, architecture, and CS literature");
        Category accessories = getOrCreateCategory("Accessories", "accessories", "Desk mats, organizers, and everyday carry");

        // Ensure promo codes exist
        seedPromoCode("WELCOME10", DiscountType.PERCENT, new BigDecimal("10.00"), new BigDecimal("30.00"), 500);
        seedPromoCode("SAVE15", DiscountType.FIXED, new BigDecimal("15.00"), new BigDecimal("100.00"), 200);

        // 34 Curated e-commerce catalog products across 5 categories
        List<Product> catalog = List.of(
                // Workspace & Desk
                buildProduct(seller1, workspace, "Keychron K2 Wireless Mechanical Keyboard",
                        "Compact 75% tactile mechanical keyboard with dual Bluetooth 5.1 & USB-C connectivity, aluminum frame, and white LED backlight.",
                        "89.99", 18, 5, "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, workspace, "ErgoLift Aluminum Laptop Stand",
                        "CNC-machined anodized aluminum stand elevating laptops up to 17 inches for healthier posture and better airflow.",
                        "44.50", 27, 6, "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, workspace, "Logitech MX Master 3S Wireless Performance Mouse",
                        "Ultra-fast MagSpeed electromagnetic scrolling, 8K DPI tracking on glass, and quiet acoustic clicks.",
                        "99.99", 15, 4, "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, workspace, "Elgato Stream Deck MK.2 (15 LCD Studio Keys)",
                        "Customizable LCD keys to trigger app macros, control OBS audio, launch media, and streamline daily productivity.",
                        "149.99", 9, 3, "https://images.unsplash.com/photo-1598488035139-bdbb2231ce04?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, workspace, "BenQ ScreenBar Halo LED Monitor Light Bar",
                        "Auto-dimming monitor light bar with wireless controller, ambient backlight, and zero screen glare reflection.",
                        "179.00", 12, 3, "https://images.unsplash.com/photo-1593642702821-c8da6771f0c6?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, workspace, "Autonomous ErgoChair Pro Ergonomic Office Chair",
                        "Fully adjustable ergonomic desk chair with breathable mesh, active lumbar support, and smooth recline tilt.",
                        "499.00", 8, 2, "https://images.unsplash.com/photo-1580481077195-c266209559c5?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, workspace, "NuPhy Air75 V2 Low-Profile Wireless Mechanical Keyboard",
                        "Ultra-slim 75% mechanical keyboard with Gateron low-profile switches, custom keycaps, and multi-device Bluetooth.",
                        "119.95", 14, 4, "https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?auto=format&fit=crop&w=800&q=80"),

                // Audio & Gear
                buildProduct(seller1, audio, "Sony WH-1000XM5 Noise Cancelling Headphones",
                        "Industry-leading active noise cancellation, 30-hour battery life, multipoint connection, and crystal-clear call quality.",
                        "329.00", 4, 5, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Apple AirPods Pro (2nd Generation, MagSafe USB-C)",
                        "Active Noise Cancellation, Adaptive Audio, Conversation Awareness, Transparency mode, and up to 30 hours of battery life.",
                        "249.00", 14, 4, "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Shure SM7B Cardioid Dynamic Vocal Microphone",
                        "Legendary studio broadcast microphone delivering flat, smooth, wide-range frequency response for voice and podcasting.",
                        "399.00", 6, 2, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, audio, "Audio-Technica ATH-M50x Professional Studio Headphones",
                        "Critically acclaimed monitor headphones with 45mm large-aperture drivers, sound isolation, and 90-degree swiveling earcups.",
                        "149.00", 22, 5, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Focusrite Scarlett 2i2 4th Gen USB Audio Interface",
                        "Ultra-low-noise studio audio interface with Auto Gain, Clip Safe, and 120dB dynamic range converters for producers.",
                        "199.99", 10, 3, "https://images.unsplash.com/photo-1598488035139-bdbb2231ce04?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, audio, "Marshall Stanmore III Bluetooth Home Speaker",
                        "Iconic vintage home Bluetooth speaker with outward-angled tweeters, updated waveguides, and rich room-filling sound.",
                        "379.99", 7, 2, "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, audio, "Rode Wireless PRO Compact Microphone System",
                        "Compact dual wireless microphone system with 32-bit float on-board recording, timecode, and intelligent GainAssist.",
                        "399.00", 9, 3, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80"),

                // Electronics
                buildProduct(seller1, electronics, "USB-C 8-in-1 4K Multiport Hub",
                        "4K HDMI 60Hz, 100W PD pass-through charging, Gigabit Ethernet, SD/TF card reader, and dual USB 3.2 ports.",
                        "54.00", 8, 5, "https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, electronics, "Dell UltraSharp 27\" 4K UHD USB-C Hub Monitor",
                        "IPS Black technology display with 99% sRGB coverage, 90W USB-C power delivery, and ultra-thin infinity edge bezels.",
                        "489.00", 7, 3, "https://images.unsplash.com/photo-1547658719-da2b51169166?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, electronics, "Anker 737 Power Bank (PowerCore 24K 140W)",
                        "Two-way fast charging with ultra-clear smart digital display, 140W maximum output, and 24,000mAh capacity.",
                        "119.99", 11, 3, "https://images.unsplash.com/photo-1609592424364-75eb9a8f2762?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, electronics, "CalDigit TS4 Thunderbolt 4 18-Port Workstation Dock",
                        "Ultimate 18-port workstation docking station with 98W host charging, 2.5GbE, and dual 6K display support for Macs and PCs.",
                        "399.95", 5, 2, "https://images.unsplash.com/photo-1588702547919-26089e690ecc?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, electronics, "Logitech Brio 4K Ultra HD Pro Webcam",
                        "4K webcam with RightLight 3 HDR technology, dual omni-directional noise-canceling mics, and 90-degree field of view.",
                        "139.99", 16, 4, "https://images.unsplash.com/photo-1587826080692-f439cd0b70da?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, electronics, "Samsung T7 Shield 2TB Portable Rugged SSD",
                        "Rugged IP65 water and dust resistant USB 3.2 Gen 2 portable solid state drive with up to 1050MB/s transfer speeds.",
                        "169.99", 20, 5, "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, electronics, "Raspberry Pi 5 Starter Kit (8GB RAM)",
                        "Quad-core 2.4GHz 64-bit Arm processor kit with active cooler, official power supply, and 64GB preloaded microSD.",
                        "129.99", 12, 3, "https://images.unsplash.com/photo-1629654297299-c8506221ca97?auto=format&fit=crop&w=800&q=80"),

                // Books & Learning
                buildProduct(seller2, books, "Designing Data-Intensive Applications (Paperback)",
                        "Essential distributed systems and database architecture reference by Martin Kleppmann for software engineers and CS students.",
                        "38.00", 12, 5, "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, books, "Clean Code: Handbook of Agile Software Craftsmanship",
                        "Legendary software engineering handbook by Robert C. Martin on principles and patterns of writing readable code.",
                        "42.00", 20, 5, "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, books, "System Design Interview – An Insider's Guide by Alex Xu",
                        "Practical step-by-step architectural guide to ace system design interviews and master large-scale distributed systems.",
                        "36.00", 25, 5, "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, books, "The Pragmatic Programmer: 20th Anniversary Edition",
                        "Timeless software engineering wisdom and actionable craftsmanship advice by David Thomas and Andrew Hunt.",
                        "45.50", 15, 4, "https://images.unsplash.com/photo-1497633762265-9d179a990aa6?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, books, "Understanding Distributed Systems (Second Edition)",
                        "Comprehensive introduction to distributed architectures, consensus, replication, and fault tolerance by Roberto Vitillo.",
                        "39.95", 18, 4, "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, books, "Database Internals: Storage Engines & Protocols",
                        "In-depth engineering analysis of storage engines, B-trees, LSM trees, and distributed consensus protocols by Alex Petrov.",
                        "48.00", 14, 3, "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=800&q=80"),

                // Accessories
                buildProduct(seller2, accessories, "Minimalist Wool Felt Desk Mat",
                        "Soft merino-blend felt desk pad (900x400mm) with anti-slip backing to organize keyboard, mouse, and notebook.",
                        "26.00", 3, 5, "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, accessories, "Handcrafted Leather Cable Organizer Set",
                        "Set of 5 premium full-grain leather cord keepers with snap buttons to keep charger cables and desk wires neat.",
                        "18.50", 25, 5, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, accessories, "Orbitkey Nest Portable Desk Valet & Wireless Charger",
                        "Premium customizable valet tray storage box with a 10W embedded fast wireless charging lid for desk accessories.",
                        "109.90", 8, 3, "https://images.unsplash.com/photo-1586953208448-b95a79798f07?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, accessories, "Bellroy Tech Kit Compact Travel Cable Pouch",
                        "Eco-tanned leather and recycled woven fabric tech pouch to organize chargers, cables, earbuds, and dongles.",
                        "59.00", 17, 4, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, accessories, "Ember Temperature Control Smart Mug 2 (14 oz)",
                        "App-controlled heated coffee mug maintaining precision drinking temperature (120°F - 145°F) for up to 80 minutes.",
                        "149.95", 10, 3, "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller2, accessories, "Spigen ArcField 15W Qi Fast Wireless Charging Pad",
                        "Ultra-slim aluminum alloy wireless charger with non-slip silicone base and advanced intelligent thermal dissipation.",
                        "29.99", 30, 5, "https://images.unsplash.com/photo-1586953208448-b95a79798f07?auto=format&fit=crop&w=800&q=80"),
                buildProduct(seller1, accessories, "Peak Design Everyday Tech Pouch (Charcoal)",
                        "Origami-style pocket layout cable and accessory bag with weatherproof 200D nylon canvas shell and cable pass-through.",
                        "64.95", 14, 4, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80")
        );

        for (Product p : catalog) {
            if (!productRepository.existsByName(p.getName())) {
                Product saved = productRepository.save(p);
                inventoryLogRepository.save(new InventoryLog(saved, saved.getStockQuantity(), InventoryReason.INITIAL, null));
            }
        }
    }

    private User getOrCreateSeller(String name, String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> userRepository.save(new User(
                        name,
                        email,
                        passwordEncoder.encode("seller123"),
                        Role.SELLER
                )));
    }

    private Category getOrCreateCategory(String name, String slug, String description) {
        return categoryRepository.findBySlug(slug)
                .orElseGet(() -> categoryRepository.save(new Category(name, slug, description)));
    }

    private void seedPromoCode(String code, DiscountType type, BigDecimal value, BigDecimal minOrder, int maxUses) {
        if (!promoCodeRepository.existsByCodeIgnoreCase(code)) {
            PromoCode promo = new PromoCode();
            promo.setCode(code);
            promo.setDiscountType(type);
            promo.setDiscountValue(value);
            promo.setMinOrderAmount(minOrder);
            promo.setMaxUses(maxUses);
            promo.setExpiresAt(LocalDate.now().plusYears(1));
            promoCodeRepository.save(promo);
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
