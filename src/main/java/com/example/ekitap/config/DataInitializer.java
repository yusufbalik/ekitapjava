package com.example.ekitap.config;

import com.example.ekitap.entity.*;
import com.example.ekitap.repository.BookRepository;
import com.example.ekitap.repository.CategoryRepository;
import com.example.ekitap.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      CategoryRepository categoryRepository,
                                      BookRepository bookRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {

            // 1. ADMIN AYARLARI (ŞİFRE: admin123)
            String adminEmail = "admin@ekitap.com";
            String adminPass = "admin123"; // <-- İSTEDİĞİN ŞİFRE BURADA

            Optional<User> existingAdmin = userRepository.findByEmail(adminEmail);

            if (existingAdmin.isPresent()) {
                // Admin zaten varsa şifresini GÜNCELLE (Giriş sorununu çözer)
                User admin = existingAdmin.get();
                admin.setPassword(passwordEncoder.encode(adminPass));
                admin.setRole(RoleName.ROLE_ADMIN);
                userRepository.save(admin);
                System.out.println("--- ADMIN SIFRESI GUNCELLENDI: " + adminPass + " ---");
            } else {
                // Admin yoksa OLUŞTUR
                User admin = new User();
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPass));
                admin.setRole(RoleName.ROLE_ADMIN);
                admin.setFullName("Süper Admin");
                userRepository.save(admin);
                System.out.println("--- YENI ADMIN OLUSTURULDU ---");
            }

            // 2. KATEGORİLER
            if (categoryRepository.count() == 0) {
                Category roman = new Category();
                roman.setName("Roman");
                roman.setDescription("Romanlar");
                categoryRepository.save(roman);

                Category bilim = new Category();
                bilim.setName("Bilim");
                bilim.setDescription("Bilim Kitaplari");
                categoryRepository.save(bilim);
            }

            // 3. KİTAPLAR (Eğer hiç kitap yoksa ekle)
            if (bookRepository.count() == 0) {
                List<Category> categories = categoryRepository.findAll();
                if (!categories.isEmpty()) {
                    Category cat1 = categories.get(0);
                    
                    Book b1 = new Book();
                    b1.setTitle("Java ile Programlama");
                    b1.setAuthor("Kod Yazan Adam");
                    b1.setDescription("Sifirdan Java ogrenin.");
                    b1.setCategory(cat1);
                    b1.setPrice(new BigDecimal("150.00"));
                    b1.setCoverImageUrl("https://m.media-amazon.com/images/I/51eS3ra8iWL.jpg");
                    b1.setStock(100);
                    bookRepository.save(b1);

                    Book b2 = new Book();
                    b2.setTitle("Simyaci");
                    b2.setAuthor("Paulo Coelho");
                    b2.setDescription("Bir dunya klasigi.");
                    b2.setCategory(cat1);
                    b2.setPrice(new BigDecimal("85.50"));
                    b2.setCoverImageUrl("https://images.pexels.com/photos/46274/pexels-photo-46274.jpeg");
                    b2.setStock(50);
                    bookRepository.save(b2);
                }
            }
        };
    }
}