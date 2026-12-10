
package com.agron.controller;

import com.agron.entity.CartItem;
import com.agron.entity.Order;
import com.agron.entity.OrderItem;
import com.agron.entity.Product;
import com.agron.entity.User;

import com.agron.repository.ProductRepository;
import com.agron.repository.UserRepository;

import com.agron.service.BuyerService;
import com.agron.service.CartService;
import com.agron.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/buyer")
public class BuyerController {

    @Autowired
    private BuyerService buyerService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;


    // ==========================================
    // GET LOGGED-IN BUYER
    // ==========================================

    private User getLoggedInBuyer(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException("Please login as a buyer.");
        }

        // Spring Security principal provides the logged-in email.
        String email = authentication.getName();

        // Fetch the actual database User entity.
        User buyer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AccessDeniedException("Buyer account not found."));

        // Verify buyer role.
        if (buyer.getRole() != User.Role.BUYER) {
            throw new AccessDeniedException(
                    "Access denied: Buyer account required."
            );
        }

        return buyer;
    }


    // ==========================================
    // BUYER DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        model.addAttribute("buyer", buyer);

        // Total orders placed by this buyer.
        model.addAttribute(
                "totalOrders",
                buyerService.getTotalOrders(buyer)
        );

        // Total product quantity in the cart.
        model.addAttribute(
                "cartCount",
                cartService.getTotalQuantity(buyer)
        );

        // Buyer's recent orders.
        model.addAttribute(
                "recentOrders",
                buyerService.getBuyerOrders(buyer)
        );

        return "buyer/buyer-dashboard";
    }


    // ==========================================
    // PRODUCT MARKETPLACE
    // ==========================================

    @GetMapping("/marketplace")
    public String marketplace(Model model) {

        List<Product> products = productRepository.findAll();

        model.addAttribute("products", products);

        return "buyer/marketplace";
    }


    // ==========================================
    // PRODUCT DETAILS
    // ==========================================

    @GetMapping("/product/{id}")
    public String productDetails(
            @PathVariable Long id,
            Model model) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        model.addAttribute("product", product);

        return "buyer/product-details";
    }


    // ==========================================
    // SHOPPING CART
    // ==========================================

    @GetMapping("/cart")
    public String cart(
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        List<CartItem> cartItems = cartService.getCartItems(buyer);

        model.addAttribute("cartItems", cartItems);

        model.addAttribute(
                "cartTotal",
                cartService.getCartTotal(buyer)
        );

        model.addAttribute(
                "totalQuantity",
                cartService.getTotalQuantity(buyer)
        );

        model.addAttribute("buyer", buyer);

        return "buyer/cart";
    }


    // ==========================================
    // ADD PRODUCT TO CART
    // ==========================================

    @PostMapping("/cart/add/{productId}")
    public String addToCart(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication) {

        User buyer = getLoggedInBuyer(authentication);

        cartService.addToCart(buyer, productId, quantity);

        return "redirect:/buyer/cart";
    }


    // ==========================================
    // UPDATE CART QUANTITY
    // ==========================================

    @PostMapping("/cart/update/{productId}")
    public String updateCart(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            Authentication authentication) {

        User buyer = getLoggedInBuyer(authentication);

        cartService.updateQuantity(buyer, productId, quantity);

        return "redirect:/buyer/cart";
    }


    // ==========================================
    // REMOVE PRODUCT FROM CART
    // ==========================================

    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(
            @PathVariable Long productId,
            Authentication authentication) {

        User buyer = getLoggedInBuyer(authentication);

        cartService.removeFromCart(buyer, productId);

        return "redirect:/buyer/cart";
    }


    // ==========================================
    // CHECKOUT PAGE
    // ==========================================

    @GetMapping("/checkout")
    public String checkout(
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        List<CartItem> cartItems = cartService.getCartItems(buyer);

        if (cartItems.isEmpty()) {
            return "redirect:/buyer/cart";
        }

        model.addAttribute("buyer", buyer);
        model.addAttribute("cartItems", cartItems);

        model.addAttribute(
                "cartTotal",
                cartService.getCartTotal(buyer)
        );

        return "buyer/checkout";
    }


    // ==========================================
    // PLACE ORDER
    // ==========================================

    @PostMapping("/checkout/place-order")
    public String placeOrder(
            @RequestParam String deliveryAddress,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam String paymentMethod,
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        try {

            Order order = orderService.placeOrder(
                    buyer,
                    deliveryAddress,
                    city,
                    state,
                    pincode,
                    paymentMethod
            );

            return "redirect:/buyer/order-success/" + order.getId();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("buyer", buyer);

            model.addAttribute(
                    "cartItems",
                    cartService.getCartItems(buyer)
            );

            model.addAttribute(
                    "cartTotal",
                    cartService.getCartTotal(buyer)
            );

            return "buyer/checkout";
        }
    }


    // ==========================================
    // ORDER SUCCESS PAGE
    // ==========================================

    @GetMapping("/order-success/{orderId}")
    public String orderSuccess(
            @PathVariable Long orderId,
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        Order order = buyerService.getOrderById(orderId, buyer);

        model.addAttribute("buyer", buyer);
        model.addAttribute("order", order);

        return "buyer/order-success";
    }


    // ==========================================
    // MY ORDERS
    // ==========================================

    @GetMapping("/orders")
    public String myOrders(
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        model.addAttribute("buyer", buyer);

        model.addAttribute(
                "orders",
                buyerService.getBuyerOrders(buyer)
        );

        return "buyer/my-orders";
    }


    // ==========================================
    // ORDER DETAILS
    // ==========================================

    @GetMapping("/orders/{orderId}")
    public String orderDetails(
            @PathVariable Long orderId,
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        // Verify that this order belongs to the logged-in buyer.
        Order order = buyerService.getOrderById(orderId, buyer);

        List<OrderItem> items =
                orderService.getOrderItems(orderId, buyer);

        model.addAttribute("buyer", buyer);
        model.addAttribute("order", order);
        model.addAttribute("orderItems", items);

        return "buyer/order-details";
    }


    // ==========================================
    // CANCEL ORDER
    // ==========================================

    @PostMapping("/orders/cancel/{orderId}")
    public String cancelOrder(
            @PathVariable Long orderId,
            Authentication authentication) {

        User buyer = getLoggedInBuyer(authentication);

        orderService.cancelOrder(orderId, buyer);

        return "redirect:/buyer/orders";
    }


    // ==========================================
    // MY PROFILE
    // ==========================================

    @GetMapping("/profile")
    public String profile(
            Authentication authentication,
            Model model) {

        User buyer = getLoggedInBuyer(authentication);

        model.addAttribute("buyer", buyer);

        return "buyer/profile";
    }

}
