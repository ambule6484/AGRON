
package com.agron.repository;

import com.agron.entity.Order;
import com.agron.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find all orders placed by a buyer
    List<Order> findByBuyer(User buyer);

    // Find a particular order belonging to a buyer
    Optional<Order> findByIdAndBuyer(Long id, User buyer);

    // Find orders by their status
    List<Order> findByOrderStatus(Order.OrderStatus orderStatus);

    // Find orders by buyer and status
    List<Order> findByBuyerAndOrderStatus(
            User buyer, Order.OrderStatus orderStatus);

    // Find orders by payment status
    List<Order> findByPaymentStatus(Order.PaymentStatus paymentStatus);

    // Count total orders placed by a buyer
    long countByBuyer(User buyer);

    // Check whether buyer has placed any orders
    boolean existsByBuyer(User buyer);
}
