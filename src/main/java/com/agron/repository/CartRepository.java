
package com.agron.repository;

import com.agron.entity.Cart;
import com.agron.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Find cart by buyer
    Optional<Cart> findByBuyer(User buyer);

    // Check whether buyer already has a cart
    boolean existsByBuyer(User buyer);

    // Delete cart by buyer
    void deleteByBuyer(User buyer);
}
