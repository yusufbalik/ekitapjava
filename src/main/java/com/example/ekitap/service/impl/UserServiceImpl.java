package com.example.ekitap.service.impl;

import com.example.ekitap.entity.RoleName;
import com.example.ekitap.entity.User;
import com.example.ekitap.repository.UserRepository;
import com.example.ekitap.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(User user) {

        // 1️⃣ Email zaten var mı?
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Bu email ile kayıtlı kullanıcı zaten var");
        }

        // 2️⃣ Şifreyi BCrypt ile encode et (KRİTİK)
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 3️⃣ Rol atanmadıysa default USER yap
        if (user.getRole() == null) {
            user.setRole(RoleName.ROLE_USER);
        }

        // 4️⃣ Kaydet
        return userRepository.save(user);
    }

    /**
     * Email ile kullanıcı bulma
     * (Login ve Security tarafı kullanıyor)
     */
    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
}
