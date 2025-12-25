package com.example.ekitap.service;

import com.example.ekitap.entity.Order;
import com.example.ekitap.entity.OrderStatus;
import com.example.ekitap.entity.User;

import java.util.List;

public interface OrderService {

    Order createOrder(User user, Long bookId, int quantity);

    List<Order> getOrdersForUser(User user);

    List<Order> getAllOrders();

    Order updateOrderStatus(Long orderId, OrderStatus status);
}
