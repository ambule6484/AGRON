
package com.agron.repository;

import com.agron.entity.CartItem;
import com.agron.entity.Cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Find all items in a cart
    List<CartItem> findByCart(Cart cart);

    // Find a particular product in a cart
    Optional<CartItem> findByCartAndProductId(Cart cart, Long productId);

    // Count items in a cart
    long countByCart(Cart cart);

    // Delete a particular item from cart
    void deleteByCartAndProductId(Cart cart, Long productId);

    // Delete all items from a cart
    void deleteByCart(Cart cart);
}
