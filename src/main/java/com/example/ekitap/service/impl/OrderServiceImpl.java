package com.example.ekitap.service.impl;

import com.example.ekitap.entity.Book;
import com.example.ekitap.entity.Order;
import com.example.ekitap.entity.OrderStatus;
import com.example.ekitap.entity.User;
import com.example.ekitap.repository.BookRepository;
import com.example.ekitap.repository.OrderRepository;
import com.example.ekitap.service.OrderService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }
    
    @Override
    public Order createOrder(User user, Long bookId, int quantity) {
        // Web arayüzünden tetiklenen siparişler için kullanılır
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Kitap bulunamadı"));

        Order order = new Order();
        order.setUser(user);
        order.setBook(book);
        order.setQuantity(quantity);
        order.setStatus(OrderStatus.OLUSTURULDU); // Varsayılan durum

        // Web tarafında fiyatın null kalmaması için hesaplamayı açtık
        if (book.getPrice() != null) {
            order.setTotalPrice(book.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        return orderRepository.save(order);
    }


    @Override
    public List<Order> getOrdersForUser(User user) {
        return orderRepository.findByUser(user);
    }

    @Override
    public List<Order> getAllOrders() {
        // ADMIN PANELİ GÜNCELLEMESİ:
        // Siparişleri ID'ye göre tersten (En yeniden eskiye) sıralar.
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Override
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sipariş bulunamadı"));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
}