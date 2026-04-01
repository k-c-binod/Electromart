package com.electromart.config;

import com.electromart.entity.Category;
import com.electromart.entity.Product;
import com.electromart.entity.User;
import com.electromart.repository.CategoryRepository;
import com.electromart.repository.ProductRepository;
import com.electromart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (userRepository.count() == 0) {
                // Create admin user
                User admin = User.builder()
                        .name("Admin User")
                        .email("admin@electromart.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(User.Role.ADMIN)
                        .phone("9999999999")
                        .build();
                userRepository.save(admin);

                // Create test user
                User user = User.builder()
                        .name("John Doe")
                        .email("user@electromart.com")
                        .password(passwordEncoder.encode("user123"))
                        .role(User.Role.USER)
                        .phone("8888888888")
                        .build();
                userRepository.save(user);

                log.info("✅ Default users created: admin@electromart.com / admin123");
            }

            if (categoryRepository.count() == 0) {
                List<Category> categories = List.of(
                        Category.builder().name("Smartphones").description("Latest smartphones & accessories").icon("📱").build(),
                        Category.builder().name("Laptops").description("Laptops, notebooks & ultrabooks").icon("💻").build(),
                        Category.builder().name("Tablets").description("iPads, Android tablets & e-readers").icon("📟").build(),
                        Category.builder().name("Audio").description("Headphones, speakers & earbuds").icon("🎧").build(),
                        Category.builder().name("Cameras").description("DSLRs, mirrorless & action cameras").icon("📷").build(),
                        Category.builder().name("Wearables").description("Smartwatches & fitness trackers").icon("⌚").build(),
                        Category.builder().name("Gaming").description("Consoles, controllers & accessories").icon("🎮").build(),
                        Category.builder().name("TV & Displays").description("TVs, monitors & projectors").icon("📺").build()
                );
                categoryRepository.saveAll(categories);
                log.info("✅ Categories initialized");

                // Sample products
                Category smartphones = categories.get(0);
                Category laptops = categories.get(1);
                Category audio = categories.get(3);
                Category gaming = categories.get(6);

                List<Product> products = List.of(
                        Product.builder().name("iPhone 15 Pro").brand("Apple")
                                .price(new BigDecimal("134900")).discountPrice(new BigDecimal("129900"))
                                .stock(50).category(smartphones).featured(true).active(true)
                                .description("Apple iPhone 15 Pro with A17 Pro chip, titanium design and 48MP camera system.")
                                .imageUrl("https://images.unsplash.com/photo-1696446701796-da61225697cc?w=400").build(),
                        Product.builder().name("Samsung Galaxy S24 Ultra").brand("Samsung")
                                .price(new BigDecimal("129999")).discountPrice(new BigDecimal("119999"))
                                .stock(35).category(smartphones).featured(true).active(true)
                                .description("Samsung Galaxy S24 Ultra with S Pen, 200MP camera and AI features.")
                                .imageUrl("https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=400").build(),
                        Product.builder().name("MacBook Pro 14\"").brand("Apple")
                                .price(new BigDecimal("199900")).discountPrice(new BigDecimal("189900"))
                                .stock(20).category(laptops).featured(true).active(true)
                                .description("MacBook Pro with M3 Pro chip, Liquid Retina XDR display and up to 22 hours battery.")
                                .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400").build(),
                        Product.builder().name("Dell XPS 15").brand("Dell")
                                .price(new BigDecimal("159990")).discountPrice(new BigDecimal("149990"))
                                .stock(15).category(laptops).featured(false).active(true)
                                .description("Dell XPS 15 with Intel Core i9, 4K OLED display and NVIDIA RTX 4060.")
                                .imageUrl("https://images.unsplash.com/photo-1593642702821-c8da6771f0c6?w=400").build(),
                        Product.builder().name("Sony WH-1000XM5").brand("Sony")
                                .price(new BigDecimal("29990")).discountPrice(new BigDecimal("24990"))
                                .stock(80).category(audio).featured(true).active(true)
                                .description("Industry-leading noise cancelling headphones with 30-hour battery life.")
                                .imageUrl("https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=400").build(),
                        Product.builder().name("PlayStation 5").brand("Sony")
                                .price(new BigDecimal("54990")).discountPrice(null)
                                .stock(10).category(gaming).featured(true).active(true)
                                .description("PlayStation 5 console with ultra-high speed SSD and 4K gaming.")
                                .imageUrl("https://images.unsplash.com/photo-1607853202273-797f1c22a38e?w=400").build(),
                        Product.builder().name("OnePlus 12").brand("OnePlus")
                                .price(new BigDecimal("64999")).discountPrice(new BigDecimal("59999"))
                                .stock(40).category(smartphones).featured(false).active(true)
                                .description("OnePlus 12 with Snapdragon 8 Gen 3, 50MP triple camera and 100W charging.")
                                .imageUrl("https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400").build(),
                        Product.builder().name("Apple AirPods Pro 2").brand("Apple")
                                .price(new BigDecimal("24900")).discountPrice(new BigDecimal("22900"))
                                .stock(60).category(audio).featured(false).active(true)
                                .description("AirPods Pro with H2 chip, adaptive transparency and USB-C charging.")
                                .imageUrl("https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?w=400").build()
                );
                productRepository.saveAll(products);
                log.info("✅ Sample products initialized");
            }
        };
    }
}
