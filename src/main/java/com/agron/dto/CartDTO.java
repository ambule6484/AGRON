
package com.agron.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartDTO {

    private Long cartId;

    private Long buyerId;

    private List<CartItemDTO> items = new ArrayList<>();

    private Integer totalQuantity;

    private BigDecimal totalAmount;

    // Default Constructor
    public CartDTO() {
    }

    // Parameterized Constructor
    public CartDTO(Long cartId, Long buyerId,
                   List<CartItemDTO> items,
                   Integer totalQuantity,
                   BigDecimal totalAmount) {

        this.cartId = cartId;
        this.buyerId = buyerId;
        this.items = items;
        this.totalQuantity = totalQuantity;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public List<CartItemDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemDTO> items) {
        this.items = items;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    // Nested Cart Item DTO
    public static class CartItemDTO {

        private Long productId;

        private String productName;

        private String imageUrl;

        private BigDecimal price;

        private Integer quantity;

        private String unit;

        private BigDecimal subtotal;

        public CartItemDTO() {
        }

        public CartItemDTO(Long productId, String productName,
                           String imageUrl, BigDecimal price,
                           Integer quantity, String unit,
                           BigDecimal subtotal) {

            this.productId = productId;
            this.productName = productName;
            this.imageUrl = imageUrl;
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
