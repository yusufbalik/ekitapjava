package com.example.ekitap.repository;

import com.example.ekitap.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // Bu import önemli!

public interface UserRepository extends JpaRepository<User, Long> {

    // Mevcut olan (Bunu silme)
    Optional<User> findByEmail(String email);

    // !!! EKSİK OLAN VE EKLEMEN GEREKEN SATIR BU !!!
    // Bunu eklediğin an hata gidecek.
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);
}