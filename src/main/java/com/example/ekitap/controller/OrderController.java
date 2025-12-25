package com.example.ekitap.controller;

import com.example.ekitap.entity.Book;
import com.example.ekitap.entity.Order;
import com.example.ekitap.entity.OrderStatus;
import com.example.ekitap.entity.User;
import com.example.ekitap.repository.OrderRepository;
import com.example.ekitap.repository.UserRepository;
import com.example.ekitap.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import org.springframework.ui.Model;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;


    @GetMapping("/my")
    public String myOrders(Model model, Principal principal) {

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        List<Order> orders = orderRepository.findByUser(user);

        model.addAttribute("orders", orders);

        return "orders/my-orders";
    }
    @PostMapping("/create")
    public String createOrder(@RequestParam Long bookId,
                              @RequestParam int quantity,
                              Principal principal) {

        // Kitap getir
        Book book = bookService.getById(bookId);

        // Stok kontrolü
        Integer stock = book.getStock();
        if (stock == null) {
            stock = 0;
        }

        // Stok bitti veya istenen adet stoktan fazla ise sipariş oluşturma
        if (stock <= 0 || quantity > stock) {
            return "redirect:/books/" + bookId + "?error=stock";
        }

        // Kullanıcı getir
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        // Sipariş oluştur
        Order order = new Order();
        order.setBook(book);
        order.setUser(user);
        order.setQuantity(quantity);

        // BigDecimal toplam fiyat
        BigDecimal total = book.getPrice().multiply(BigDecimal.valueOf(quantity));
        order.setTotalPrice(total);

        // Enum sipariş durumu
        order.setStatus(OrderStatus.OLUSTURULDU);

        orderRepository.save(order);

        // Stok düş
        book.setStock(stock - quantity);
        bookService.save(book);

        return "redirect:/orders/my";
    }
}
