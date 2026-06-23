package com.milktea.order.config;

import com.milktea.order.entity.Product;
import com.milktea.order.entity.User;
import com.milktea.order.repository.ProductRepository;
import com.milktea.order.repository.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            createUserIfMissing("admin@milktea.com", "0900000001", "ROLE_ADMIN");
            createUserIfMissing("staff@milktea.com", "0900000002", "ROLE_STAFF");
            createUserIfMissing("customer@milktea.com", "0900000003", "ROLE_USER");
            seedProducts();
        };
    }

    private void createUserIfMissing(String email, String phone, String role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = User.builder()
                .email(email)
                .phone(phone)
                .password(passwordEncoder.encode("123456"))
                .role(role)
                .build();
        userRepository.save(user);
    }

    private void seedProducts() {
        if (productRepository.count() > 0) {
            return;
        }

        productRepository.save(Product.builder()
                .name("Tra sua tran chau duong den")
                .description("Tra sua vi truyen thong voi tran chau duong den")
                .price(new BigDecimal("45000"))
                .size("M")
                .toppings("Tran chau den")
                .build());

        productRepository.save(Product.builder()
                .name("Tra oolong sua")
                .description("Oolong thom nhe ket hop sua tuoi")
                .price(new BigDecimal("50000"))
                .size("L")
                .toppings("Pudding trung")
                .build());
    }
}
