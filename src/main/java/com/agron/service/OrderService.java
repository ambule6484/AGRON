
package com.agron.service;

import com.agron.entity.CartItem;
import com.agron.entity.Order;
import com.agron.entity.OrderItem;
import com.agron.entity.User;

import com.agron.repository.OrderRepository;
import com.agron.repository.OrderItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;

    // Constructor Injection
    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartService cartService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
    }

    // Place order from buyer's cart
    public Order placeOrder(User buyer,
                            String deliveryAddress,
                            String city,
                            String state,
                            String pincode,
                            String paymentMethod) {

        List<CartItem> cartItems = cartService.getCartItems(buyer);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException(
                    "Your shopping cart is empty");
        }

        if (deliveryAddress == null || deliveryAddress.isBlank()
                || city == null || city.isBlank()
                || state == null || state.isBlank()
                || pincode == null || pincode.isBlank()) {

            throw new IllegalArgumentException(
                    "Please provide complete delivery details");
        }

        // Calculate total amount
        BigDecimal totalAmount = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create order
        Order order = new Order();

        order.setBuyer(buyer);
        order.setTotalAmount(totalAmount);
        order.setDeliveryAddress(deliveryAddress);
        order.setCity(city);
        order.setState(state);
        order.setPincode(pincode);
        order.setPaymentMethod(paymentMethod);

        order.setOrderStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);

        Order savedOrder = orderRepository.save(order);

        // Create order items
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(savedOrder);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setSeller(cartItem.getProduct().getSeller());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());

            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);

        // Clear cart after successful order creation
        cartService.clearCart(buyer);

        return savedOrder;
    }

    // Get all orders of a buyer
    @Transactional(readOnly = true)
    public List<Order> getBuyerOrders(User buyer) {

        return orderRepository.findByBuyer(buyer);
    }

    // Get particular order of buyer
    @Transactional(readOnly = true)
    public Order getOrderDetails(Long orderId, User buyer) {

        return orderRepository.findByIdAndBuyer(orderId, buyer)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    // Get order items using Order ID and Buyer
    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItems(Long orderId, User buyer) {

        Order order = getOrderDetails(orderId, buyer);

        return orderItemRepository.findByOrder(order);
    }

    // Get order items using Order object
    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItems(Order order) {

        return orderItemRepository.findByOrder(order);
    }

    // Cancel buyer's pending or confirmed order
    public void cancelOrder(Long orderId, User buyer) {

        Order order = getOrderDetails(orderId, buyer);

        if (order.getOrderStatus() != Order.OrderStatus.PENDING
                && order.getOrderStatus()
                != Order.OrderStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "This order cannot be cancelled");
        }

        order.setOrderStatus(Order.OrderStatus.CANCELLED);

        orderRepository.save(order);
    }

    // Get total orders
    @Transactional(readOnly = true)
    public long getTotalOrders(User buyer) {

        return orderRepository.countByBuyer(buyer);
    }

    // Check whether buyer has orders
    @Transactional(readOnly = true)
    public boolean hasOrders(User buyer) {

        return orderRepository.existsByBuyer(buyer);
    }
}
