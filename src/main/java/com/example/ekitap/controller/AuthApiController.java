package com.example.ekitap.controller;

import com.example.ekitap.entity.RoleName;
import com.example.ekitap.entity.User;
import com.example.ekitap.repository.UserRepository;
import com.example.ekitap.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- MOBİL İÇİN KAYIT OLMA (HATA VERMEYEN VERSİYON) ---
    @PostMapping("/register")
    public ResponseEntity<?> mobileRegister(@RequestBody Map<String, String> request) {
        try {
            // Verileri "Map" içinden elle çekiyoruz. Bu sayede Enum hatası çıkmaz.
            String email = request.get("email");
            String password = request.get("password");
            String fullName = request.get("fullName"); // Frontend 'fullName' gönderiyor

            // 1. Temizlik
            if (email != null) email = email.trim().toLowerCase();

            // 2. Kontroller
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "E-posta zorunludur."));
            }
            if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Bu e-posta zaten kayıtlı."));
            }

            // 3. Kullanıcıyı Elle Oluşturuyoruz
            User user = new User();
            user.setEmail(email);
            user.setPassword(password); // Service bunu hashleyecek
            user.setFullName(fullName);
            
            // KİLİT NOKTA: Rolü biz elle atıyoruz, hatayı engelliyoruz.
            user.setRole(RoleName.ROLE_USER); 

            userService.registerUser(user);

            System.out.println("✅ MOBİL KAYIT BAŞARILI (Veritabanına Yazıldı): " + email);
            return ResponseEntity.ok(Map.of("message", "Kayıt başarılı", "email", email));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", "Kayıt hatası: " + e.getMessage()));
        }
    }

    // --- MOBİL İÇİN GİRİŞ YAPMA ---
    @PostMapping("/login")
    public ResponseEntity<?> mobileLogin(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email ve şifre giriniz."));
        }

        email = email.trim().toLowerCase();

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElse(null);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            System.out.println("✅ MOBİL GİRİŞ BAŞARILI: " + email);
            return ResponseEntity.ok(Map.of(
                "message", "Giriş başarılı",
                "email", user.getEmail(),
                "fullName", user.getFullName() != null ? user.getFullName() : user.getEmail(),
                "role", user.getRole()
            ));
        } else {
            System.out.println("❌ Giriş Başarısız (Şifre veya Kullanıcı Yanlış): " + email);
            return ResponseEntity.status(401).body(Map.of("message", "Hatalı e-posta veya şifre"));
        }
    }
}