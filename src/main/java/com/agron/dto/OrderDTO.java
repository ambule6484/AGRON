
package com.agron.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDTO {

    private Long orderId;

    private Long buyerId;

    private BigDecimal totalAmount;

    private String deliveryAddress;

    private String city;

    private String state;

    private String pincode;

    private String orderStatus;

    private String paymentStatus;

    private String paymentMethod;

    private LocalDateTime orderDate;

    private List<OrderItemDTO> items = new ArrayList<>();

    // Default Constructor
    public OrderDTO() {
    }

    // Parameterized Constructor
    public OrderDTO(Long orderId, Long buyerId,
                    BigDecimal totalAmount,
                    String deliveryAddress,
                    String city, String state,
                    String pincode,
                    String orderStatus,
                    String paymentStatus,
                    String paymentMethod,
                    LocalDateTime orderDate,
                    List<OrderItemDTO> items) {

        this.orderId = orderId;
        this.buyerId = buyerId;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
        this.orderDate = orderDate;
        this.items = items;
    }

    // Getters and Setters

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    // Nested Order Item DTO
    public static class OrderItemDTO {

        private Long productId;

        private String productName;

        private String imageUrl;

        private String sellerName;

        private BigDecimal price;

        private Integer quantity;

        private String unit;

        private BigDecimal subtotal;

        public OrderItemDTO() {
        }

        public OrderItemDTO(Long productId, String productName,
                            String imageUrl, String sellerName,
                            BigDecimal price, Integer quantity,
                            String unit, BigDecimal subtotal) {

            this.productId = productId;
            this.productName = productName;
            this.imageUrl = imageUrl;
            this.sellerName = sellerName;
            this.price = price;
            this.quantity = quantity;
            this.unit = unit;
            this.subtotal = subtotal;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getSellerName() {
            return sellerName;
        }

        public void setSellerName(String sellerName) {
            this.sellerName = sellerName;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }
    }
}
