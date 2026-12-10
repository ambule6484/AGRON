
package com.agron.service;

import com.agron.entity.Cart;
import com.agron.entity.CartItem;
import com.agron.entity.Product;
import com.agron.entity.User;

import com.agron.repository.CartRepository;
import com.agron.repository.CartItemRepository;
import com.agron.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    // Constructor Injection
    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // Get existing cart or create new cart
    public Cart getBuyerCart(User buyer) {

        return cartRepository.findByBuyer(buyer)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setBuyer(buyer);
                    return cartRepository.save(cart);
                });
    }

    // Get all items from buyer's cart
    @Transactional(readOnly = true)
    public List<CartItem> getCartItems(User buyer) {

        Cart cart = cartRepository.findByBuyer(buyer)
                .orElse(null);

        if (cart == null) {
            return List.of();
        }

        return cartItemRepository.findByCart(cart);
    }

    // Add product to cart
    public CartItem addToCart(User buyer, Long productId,
                              Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        Cart cart = getBuyerCart(buyer);

        // Check whether product already exists in cart
        CartItem cartItem = cartItemRepository
                .findByCartAndProductId(cart, productId)
                .orElse(null);

        if (cartItem != null) {

            // Increase existing quantity
            cartItem.setQuantity(
                    cartItem.getQuantity() + quantity);

        } else {

            // Create new cart item
            cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setPrice(product.getPrice());
        }

        return cartItemRepository.save(cartItem);
    }

    // Update product quantity
    public CartItem updateQuantity(User buyer, Long productId,
                                   Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Cart cart = getBuyerCart(buyer);

        CartItem cartItem = cartItemRepository
                .findByCartAndProductId(cart, productId)
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        cartItem.setQuantity(quantity);

        return cartItemRepository.save(cartItem);
    }

    // Remove product from cart
    public void removeFromCart(User buyer, Long productId) {

        Cart cart = getBuyerCart(buyer);

        cartItemRepository.deleteByCartAndProductId(
                cart, productId);
    }

    // Clear entire shopping cart
    public void clearCart(User buyer) {

        Cart cart = cartRepository.findByBuyer(buyer)
                .orElse(null);

        if (cart != null) {
            cartItemRepository.deleteByCart(cart);
        }
    }

    // Calculate total cart amount
    @Transactional(readOnly = true)
    public BigDecimal getCartTotal(User buyer) {

        return getCartItems(buyer)
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Count total products in cart (including quantities)
    @Transactional(readOnly = true)
    public int getTotalQuantity(User buyer) {

        return getCartItems(buyer)
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
