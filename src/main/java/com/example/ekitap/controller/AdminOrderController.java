package com.example.ekitap.controller;

import com.example.ekitap.entity.Order;
import com.example.ekitap.entity.OrderStatus;
import com.example.ekitap.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Tüm siparişleri listele
    @GetMapping
    public String listOrders(Model model) {
        List<Order> orders = orderService.getAllOrders(); // Serviste bu metodun olduğundan emin olacağız
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values()); // Dropdown için Enum değerleri
        return "admin/orders";
    }

    // Sipariş Durumunu Güncelle (Teslim Edildi, İptal vs.)
    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam("status") OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }
}