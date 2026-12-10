
package com.agron.repository;

import com.agron.entity.Product;
import com.agron.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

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
    List<Product> findBySellerAndCategoryIgnoreCase(User seller, String category);

}
