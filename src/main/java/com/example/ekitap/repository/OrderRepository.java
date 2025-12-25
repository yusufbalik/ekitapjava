package com.example.ekitap.repository;

import com.example.ekitap.entity.Order;
import com.example.ekitap.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);
    int countByBook_Id(Long bookId);

}
