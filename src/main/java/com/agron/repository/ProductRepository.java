
package com.agron.repository;

import com.agron.entity.Product;
import com.agron.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ==========================================
    // SELLER PRODUCT MANAGEMENT
    // ==========================================

    // Find all products added by a particular seller
    List<Product> findBySeller(User seller);

    // Find a particular product belonging to a seller
    Optional<Product> findByIdAndSeller(Long id, User seller);

    // Search products by name
    List<Product> findByProductNameContainingIgnoreCase(String keyword);

    // Find all available products
    List<Product> findByAvailableTrue();

    // Find available products by category
    List<Product> findByCategoryIgnoreCaseAndAvailableTrue(String category);

    // Find products by category
    List<Product> findByCategoryIgnoreCase(String category);

    // Count products added by a seller
    long countBySeller(User seller);

    // Count available products added by a seller
    long countBySellerAndAvailableTrue(User seller);

    // Find products by seller and category
    List<Product> findBySellerAndCategoryIgnoreCase(
            User seller,
            String category
    );


    // ==========================================
    // ADMIN MARKETPLACE MANAGEMENT
    // ==========================================

    // Find all products, newest first
    List<Product> findAllByOrderByCreatedAtDesc();

    // Find all active products
    List<Product> findAllByAvailableTrueOrderByCreatedAtDesc();

    // Find all inactive products
    List<Product> findAllByAvailableFalseOrderByCreatedAtDesc();

    // Count all active products
    long countByAvailableTrue();

    // Count all inactive products
    long countByAvailableFalse();

    // Find products by availability
    List<Product> findByAvailable(boolean available);

    // Search products by name and availability
    List<Product> findByProductNameContainingIgnoreCaseAndAvailable(
            String productName,
            boolean available
    );

    // Find products by category and availability
    List<Product> findByCategoryIgnoreCaseAndAvailable(
            String category,
            boolean available
    );


    // ==========================================
    // MARKETPLACE CATEGORY MANAGEMENT
    // ==========================================

    // Get all distinct product categories
    @Query("""
            SELECT DISTINCT p.category
            FROM Product p
            WHERE p.category IS NOT NULL
            AND p.category <> ''
            ORDER BY p.category ASC
            """)
    List<String> findAllDistinctCategories();


    // ==========================================
    // MARKETPLACE SEARCH
    // ==========================================

    // Search products by name or category
    @Query("""
            SELECT p
            FROM Product p
            WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY p.createdAt DESC
            """)
    List<Product> searchMarketplaceProducts(
            @Param("keyword") String keyword
    );

}
