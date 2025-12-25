package com.example.ekitap.config;

import com.example.ekitap.entity.User;
import com.example.ekitap.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDetailsServiceImpl(UserRepository userRepository,
                                  PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı"));

        String dbPassword = user.getPassword();

        // 🔴 KRİTİK KISIM: BCrypt değilse ve düz şifre ise
        boolean isBCrypt = dbPassword != null && dbPassword.startsWith("$2a$");

        if (!isBCrypt) {
            // Kullanıcı ilk girişte doğru şifreyi girerse
            // Spring bu aşamada matches kontrolünü yapar
            // Biz burada sadece YÜKSELTMEYİ yapıyoruz
            String upgraded = passwordEncoder.encode(dbPassword);
            user.setPassword(upgraded);
            userRepository.save(user);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
