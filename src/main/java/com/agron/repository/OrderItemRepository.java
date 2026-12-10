
package com.agron.repository;

import com.agron.entity.Order;
import com.agron.entity.OrderItem;
import com.agron.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Get all items belonging to an order
    List<OrderItem> findByOrder(Order order);

    // Get all items sold by a particular seller
    List<OrderItem> findBySeller(User seller);

    // Get items belonging to a specific order and seller
    List<OrderItem> findByOrderAndSeller(Order order, User seller);

    // Count items in an order
    long countByOrder(Order order);

    // Delete all items belonging to an order
    void deleteByOrder(Order order);
}
