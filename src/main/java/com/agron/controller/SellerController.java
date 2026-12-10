
package com.agron.controller;

import com.agron.entity.Product;
import com.agron.entity.User;
import com.agron.repository.ProductRepository;
import com.agron.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/seller")
public class SellerController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;


    // ==========================================
    // SELLER DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        User seller = getLoggedInSeller(authentication);

        List<Product> products =
                productRepository.findBySeller(seller);

        model.addAttribute("seller", seller);
        model.addAttribute("products", products);
        model.addAttribute("totalProducts", products.size());

        return "seller/seller-dashboard";
    }


    // ==========================================
    // SHOW ADD PRODUCT PAGE
    // ==========================================

    @GetMapping("/products/add")
    public String showAddProductPage(
            Authentication authentication,
            Model model) {

        User seller = getLoggedInSeller(authentication);

        model.addAttribute("seller", seller);
        model.addAttribute("product", new Product());

        return "seller/add-product";
    }


    // ==========================================
    // SAVE NEW PRODUCT
    // ==========================================

    @PostMapping("/products/add")
    public String addProduct(
            @ModelAttribute("product") Product product,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User seller = getLoggedInSeller(authentication);

        // Assign product to logged-in seller
        product.setSeller(seller);

        // New products are available by default
        product.setAvailable(true);

        productRepository.save(product);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Product added successfully!"
        );

        return "redirect:/seller/dashboard";
    }


    // ==========================================
    // VIEW ALL SELLER PRODUCTS
    // ==========================================

    @GetMapping("/products")
    public String viewProducts(
            Authentication authentication,
            Model model) {

        User seller = getLoggedInSeller(authentication);

        List<Product> products =
                productRepository.findBySeller(seller);

        model.addAttribute("seller", seller);
        model.addAttribute("products", products);
        model.addAttribute("totalProducts", products.size());

        return "seller/products";
    }


    // ==========================================
    // SHOW EDIT PRODUCT PAGE
    // ==========================================

    @GetMapping("/products/edit/{id}")
    public String editProduct(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        User seller = getLoggedInSeller(authentication);

        Product product = productRepository
                .findByIdAndSeller(id, seller)
                .orElse(null);

        if (product == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found!"
            );

            return "redirect:/seller/products";
        }

        model.addAttribute("seller", seller);
        model.addAttribute("product", product);

        return "seller/edit-product";
    }


    // ==========================================
    // UPDATE PRODUCT
    // ==========================================

    @PostMapping("/products/update/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @ModelAttribute("product") Product updatedProduct,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User seller = getLoggedInSeller(authentication);

        Product product = productRepository
                .findByIdAndSeller(id, seller)
                .orElse(null);

        if (product == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found!"
            );

            return "redirect:/seller/products";
        }

        // Update allowed product fields only
        product.setProductName(updatedProduct.getProductName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setQuantity(updatedProduct.getQuantity());
        product.setCategory(updatedProduct.getCategory());
        product.setImageUrl(updatedProduct.getImageUrl());
        product.setUnit(updatedProduct.getUnit());
        product.setLocation(updatedProduct.getLocation());

        // Seller and availability are not changed by this form
        productRepository.save(product);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Product updated successfully!"
        );

        return "redirect:/seller/products";
    }


    // ==========================================
    // DELETE PRODUCT
    // ==========================================

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User seller = getLoggedInSeller(authentication);

        Product product = productRepository
                .findByIdAndSeller(id, seller)
                .orElse(null);

        if (product == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found!"
            );

            return "redirect:/seller/products";
        }

        productRepository.delete(product);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Product deleted successfully!"
        );

        return "redirect:/seller/products";
    }


    // ==========================================
    // ENABLE / DISABLE PRODUCT
    // ==========================================

    @PostMapping("/products/toggle/{id}")
    public String toggleProductAvailability(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User seller = getLoggedInSeller(authentication);

        Product product = productRepository
                .findByIdAndSeller(id, seller)
                .orElse(null);

        if (product == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found!"
            );

            return "redirect:/seller/products";
        }

        product.setAvailable(!product.isAvailable());

        productRepository.save(product);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Product availability updated!"
        );

        return "redirect:/seller/products";
    }


    // ==========================================
    // GET LOGGED-IN SELLER
    // ==========================================

    private User getLoggedInSeller(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new IllegalStateException(
                    "User is not authenticated"
            );
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Seller account not found"
                        )
                );
    }
}
