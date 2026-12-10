
package com.agron.service;

import com.agron.entity.User;
import com.agron.entity.Order;
import com.agron.entity.Cart;

import com.agron.repository.OrderRepository;
import com.agron.repository.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuyerService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    // Get all orders placed by buyer
    public List<Order> getBuyerOrders(User buyer) {
        return orderRepository.findByBuyer(buyer);
    }

    // Get buyer's total orders
    public long getTotalOrders(User buyer) {
        return orderRepository.countByBuyer(buyer);
    }

    // Get a particular order belonging to buyer
    public Order getOrderById(Long orderId, User buyer) {
        return orderRepository.findByIdAndBuyer(orderId, buyer)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    // Get buyer's cart
    public Cart getBuyerCart(User buyer) {
        return cartRepository.findByBuyer(buyer)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setBuyer(buyer);
                    return cartRepository.save(cart);
                });
    }

    // Check whether buyer has placed any orders
    public boolean hasOrders(User buyer) {
        return orderRepository.existsByBuyer(buyer);
    }
}
