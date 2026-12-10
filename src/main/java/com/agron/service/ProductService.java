
package com.agron.service;

import com.agron.entity.Product;
import com.agron.entity.User;
import com.agron.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Add New Product
    public Product addProduct(Product product, User seller) {

        product.setSeller(seller);
        product.setAvailable(true);

        return productRepository.save(product);
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    // Get Products Added By Seller
    @Transactional(readOnly = true)
    public List<Product> getSellerProducts(User seller) {

        return productRepository.findBySeller(seller);
    }

    // Get Product By ID
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with ID: " + id)
                );
    }

    // Get Seller's Product By ID
    @Transactional(readOnly = true)
    public Product getSellerProductById(Long id, User seller) {

        return productRepository.findByIdAndSeller(id, seller)
                .orElseThrow(() ->
                        new RuntimeException("Product not found!")
                );
    }

    // Update Product
    public Product updateProduct(
            Long id,
            Product updatedProduct,
            User seller) {

        Product product = getSellerProductById(id, seller);

        product.setProductName(updatedProduct.getProductName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setQuantity(updatedProduct.getQuantity());
        product.setCategory(updatedProduct.getCategory());
        product.setImageUrl(updatedProduct.getImageUrl());
        product.setUnit(updatedProduct.getUnit());
        product.setLocation(updatedProduct.getLocation());

        return productRepository.save(product);
    }

    // Delete Product
    public void deleteProduct(Long id, User seller) {

        Product product = getSellerProductById(id, seller);

        productRepository.delete(product);
    }

    // Toggle Product Availability
    public Product toggleAvailability(Long id, User seller) {

        Product product = getSellerProductById(id, seller);

        product.setAvailable(!product.isAvailable());

        return productRepository.save(product);
    }

    // Search Products By Name
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String keyword) {

        return productRepository
                .findByProductNameContainingIgnoreCase(keyword);
    }

    // Get Available Products
    @Transactional(readOnly = true)
    public List<Product> getAvailableProducts() {

        return productRepository.findByAvailableTrue();
    }

    // Get Products By Category
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {

        return productRepository
                .findByCategoryIgnoreCaseAndAvailableTrue(category);
    }
}
