package com.example.ekitap.controller;

import com.example.ekitap.entity.*;
import com.example.ekitap.repository.*;
import com.example.ekitap.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BookRepository bookRepository; 

    // --- MOBİL: SİPARİŞ OLUŞTURMA ---
    @PostMapping("/mobile-create")
    @Transactional
    public ResponseEntity<?> createMobileOrder(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("userEmail");
            if (email != null) email = email.trim().toLowerCase();

            Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Kullanıcı bulunamadı."));
            }
            User user = userOpt.get();

            List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

            for (Map<String, Object> item : items) {
                Long bookId = Long.valueOf(item.get("bookId").toString());
                int quantity = (int) item.get("quantity");

                // Kitap kontrolü
                Optional<Book> bookOpt = bookRepository.findById(bookId);
                if (bookOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Ürün (ID: " + bookId + ") artık mevcut değil. Sepeti temizleyin."));
                }

                Book book = bookOpt.get();
                if (book.getStock() == null || book.getStock() < quantity) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Stok yetersiz: " + book.getTitle()));
                }

                Order order = new Order();
                order.setBook(book);
                order.setUser(user);
                order.setQuantity(quantity);
                order.setTotalPrice(book.getPrice().multiply(BigDecimal.valueOf(quantity)));
                order.setStatus(OrderStatus.OLUSTURULDU);
                
                orderRepository.save(order);

                book.setStock(book.getStock() - quantity);
                bookService.save(book);
            }

            return ResponseEntity.ok(Map.of("message", "Sipariş başarıyla alındı! 🚀"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("message", "Sunucu hatası: " + e.getMessage()));
        }
    }

    // --- ADMİN: TÜM SİPARİŞLERİ GETİR (GÜNCELLENDİ: ARTIK ÇÖKMEZ) ---
    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders() {
        try {
            // Veritabanından çekme işlemi burada yapılıyor
            List<Order> orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
            
            List<Map<String, Object>> response = orders.stream().map(order -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", order.getId());
                // Null Check ekledik, silinmişse patlamaz
                map.put("userEmail", order.getUser() != null ? order.getUser().getEmail() : "Silinmiş Kullanıcı");
                map.put("bookTitle", order.getBook() != null ? order.getBook().getTitle() : "Silinmiş Kitap");
                map.put("coverImageUrl", (order.getBook() != null && order.getBook().getCoverImageUrl() != null) ? order.getBook().getCoverImageUrl() : "");
                map.put("quantity", order.getQuantity());
                map.put("totalPrice", order.getTotalPrice());
                map.put("status", order.getStatus());
                map.put("date", order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");
                return map;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // ARTIK HTML DEĞİL JSON DÖNECEK
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", "Veritabanı hatası: " + e.getMessage()));
        }
    }

    // --- ADMİN: DURUM GÜNCELLE ---
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Sipariş yok"));
            order.setStatus(OrderStatus.valueOf(request.get("status")));
            orderRepository.save(order);
            return ResponseEntity.ok(Map.of("message", "Durum güncellendi"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Hata: " + e.getMessage()));
        }
    }
}