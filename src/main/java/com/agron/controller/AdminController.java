
package com.agron.controller;

import com.agron.entity.User;
import com.agron.entity.Product;
import com.agron.entity.DiseaseReport;
import com.agron.entity.SoilReport;
import com.agron.entity.Announcement;

import com.agron.repository.UserRepository;
import com.agron.repository.ProductRepository;
import com.agron.repository.DiseaseReportRepository;
import com.agron.repository.SoilReportRepository;
import com.agron.repository.AnnouncementRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Comparator;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final DiseaseReportRepository diseaseReportRepository;
    private final SoilReportRepository soilReportRepository;
    private final AnnouncementRepository announcementRepository;

    @Autowired
    public AdminController(
            UserRepository userRepository,
            ProductRepository productRepository,
            DiseaseReportRepository diseaseReportRepository,
            SoilReportRepository soilReportRepository,
            AnnouncementRepository announcementRepository) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.diseaseReportRepository = diseaseReportRepository;
        this.soilReportRepository = soilReportRepository;
        this.announcementRepository = announcementRepository;
    }

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("farmerCount", userRepository.countByRole(User.Role.FARMER));
        model.addAttribute("generalCount", userRepository.countByRole(User.Role.USER));
        model.addAttribute("adminCount", userRepository.countByRole(User.Role.ADMIN));
        model.addAttribute("expertCount", userRepository.countByRole(User.Role.AGRICULTURE_EXPERT));
        model.addAttribute("sellerCount", userRepository.countByRole(User.Role.SELLER));
        model.addAttribute("buyerCount", userRepository.countByRole(User.Role.BUYER));

        model.addAttribute("activeUsers", userRepository.countByEnabledTrue());
        model.addAttribute("blockedUsers", userRepository.countByEnabledFalse());

        model.addAttribute(
                "recentUsers",
                userRepository.findTop5ByOrderByCreatedAtDesc()
        );

        return "admin/admin-dashboard";
    }

    // ==========================================
    // ALL USERS MANAGEMENT
    // ==========================================

    @GetMapping("/all-users")
    public String allUsers(Model model) {

        List<User> users = userRepository.findAllByOrderByCreatedAtDesc();

        model.addAttribute("users", users);
        model.addAttribute("totalUsers", users.size());

        addUserRoleCounts(model);

        model.addAttribute("activeUsers", userRepository.countByEnabledTrue());
        model.addAttribute("blockedUsers", userRepository.countByEnabledFalse());

        return "admin/all-users";
    }

    // ==========================================
    // FARMER MANAGEMENT
    // ==========================================

    @GetMapping("/farmers")
    public String manageFarmers(Model model) {

        List<User> farmers = userRepository.findByRole(User.Role.FARMER);

        long activeFarmers = farmers.stream()
                .filter(User::isEnabled)
                .count();

        long blockedFarmers = farmers.stream()
                .filter(user -> !user.isEnabled())
                .count();

        model.addAttribute("farmers", farmers);
        model.addAttribute("users", farmers);
        model.addAttribute("totalFarmers", farmers.size());
        model.addAttribute("activeFarmers", activeFarmers);
        model.addAttribute("blockedFarmers", blockedFarmers);
        model.addAttribute("farmerCount", farmers.size());

        model.addAttribute("activeUsers", userRepository.countByEnabledTrue());
        model.addAttribute("blockedUsers", userRepository.countByEnabledFalse());

        return "admin/farmers";
    }

    @PostMapping("/farmers/{id}/block")
    public String blockFarmer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User farmer = userRepository.findById(id).orElse(null);

        if (farmer != null && farmer.getRole() == User.Role.FARMER) {

            farmer.setEnabled(false);
            userRepository.save(farmer);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer blocked successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Farmer not found."
            );
        }

        return "redirect:/admin/farmers";
    }

    @PostMapping("/farmers/{id}/unblock")
    public String unblockFarmer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User farmer = userRepository.findById(id).orElse(null);

        if (farmer != null && farmer.getRole() == User.Role.FARMER) {

            farmer.setEnabled(true);
            userRepository.save(farmer);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer unblocked successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Farmer not found."
            );
        }

        return "redirect:/admin/farmers";
    }

    // ==========================================
    // GENERAL USER MANAGEMENT
    // ==========================================

    @GetMapping("/general-users")
    public String manageGeneralUsers(Model model) {

        List<User> generalUsers =
                userRepository.findByRole(User.Role.USER);

        long activeGeneralUsers = generalUsers.stream()
                .filter(User::isEnabled)
                .count();

        long blockedGeneralUsers = generalUsers.stream()
                .filter(user -> !user.isEnabled())
                .count();

        model.addAttribute("generalUsers", generalUsers);
        model.addAttribute("users", generalUsers);

        model.addAttribute("totalGeneralUsers", generalUsers.size());
        model.addAttribute("activeGeneralUsers", activeGeneralUsers);
        model.addAttribute("blockedGeneralUsers", blockedGeneralUsers);

        return "admin/general-users";
    }

    // ==========================================
    // ADMINISTRATOR MANAGEMENT
    // ==========================================

    @GetMapping("/administrators")
    public String manageAdministrators(Model model) {

        List<User> administrators =
                userRepository.findByRole(User.Role.ADMIN);

        long activeAdministrators = administrators.stream()
                .filter(User::isEnabled)
                .count();

        long blockedAdministrators = administrators.stream()
                .filter(user -> !user.isEnabled())
                .count();

        model.addAttribute("administrators", administrators);
        model.addAttribute("users", administrators);

        model.addAttribute("totalAdministrators", administrators.size());
        model.addAttribute("activeAdministrators", activeAdministrators);
        model.addAttribute("blockedAdministrators", blockedAdministrators);

        return "admin/administrators";
    }

    // ==========================================
    // USER VERIFICATION
    // ==========================================

    @GetMapping("/user-verification")
    public String userVerification(Model model) {
        return "admin/user-verification";
    }

    // ==========================================
    // BLOCKED USERS
    // ==========================================

    @GetMapping("/blocked-users")
    public String blockedUsers(Model model) {

        List<User> users = userRepository.findByEnabledFalse();

        long blockedFarmers = users.stream()
                .filter(user -> user.getRole() == User.Role.FARMER)
                .count();

        long blockedSellers = users.stream()
                .filter(user -> user.getRole() == User.Role.SELLER)
                .count();

        long blockedGeneralUsers = users.stream()
                .filter(user -> user.getRole() == User.Role.USER)
                .count();

        model.addAttribute("users", users);
        model.addAttribute("blockedUsers", users);
        model.addAttribute("totalBlockedUsers", users.size());

        model.addAttribute("blockedFarmers", blockedFarmers);
        model.addAttribute("blockedSellers", blockedSellers);
        model.addAttribute("blockedGeneralUsers", blockedGeneralUsers);

        return "admin/blocked-users";
    }

    // ==========================================
    // DISEASE REPORTS
    // ==========================================

    @GetMapping("/disease-reports")
    public String diseaseReports(Model model) {

        List<DiseaseReport> reports =
                diseaseReportRepository.findAllByOrderBySubmittedAtDesc();

        long totalReports = diseaseReportRepository.count();

        long pendingReports =
                diseaseReportRepository.countByStatusIgnoreCase("PENDING");

        long highSeverityReports =
                diseaseReportRepository.countBySeverityIgnoreCase("HIGH")
                + diseaseReportRepository.countBySeverityIgnoreCase("CRITICAL");

        long reviewedReports =
                diseaseReportRepository.countByStatusIgnoreCase("REVIEWED");

        List<String> cropTypes = reports.stream()
                .map(DiseaseReport::getCropName)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .sorted()
                .toList();

        model.addAttribute("reports", reports);
        model.addAttribute("totalReports", totalReports);
        model.addAttribute("pendingReports", pendingReports);
        model.addAttribute("highSeverityReports", highSeverityReports);
        model.addAttribute("reviewedReports", reviewedReports);
        model.addAttribute("cropTypes", cropTypes);

        return "admin/disease-reports";
    }

    // ==========================================
    // SOIL REPORTS
    // ==========================================

    @GetMapping("/soil-reports")
    public String soilReports(Model model) {

        List<SoilReport> reports =
                soilReportRepository.findAllByOrderByCreatedAtDesc();

        model.addAttribute("soilReports", reports);
        model.addAttribute("totalReports", reports.size());

        model.addAttribute(
                "completedReports",
                soilReportRepository.countByStatusIgnoreCase("Completed")
        );

        model.addAttribute(
                "pendingReports",
                soilReportRepository.countByStatusIgnoreCase("Pending")
        );

        model.addAttribute(
                "farmersSubmitted",
                soilReportRepository.countUniqueFarmersSubmitted()
        );

        return "admin/soil-reports";
    }

    @GetMapping("/soil-reports/{id}/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSoilReportData(
            @PathVariable Long id) {

        return soilReportRepository.findById(id)
                .map(report -> {

                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("id", report.getId());
                    data.put("farmerName", report.getFarmerName());
                    data.put("farmerEmail", report.getFarmerEmail());
                    data.put("soilType", report.getSoilType());
                    data.put("ph", report.getPh());
                    data.put("nitrogen", report.getNitrogen());
                    data.put("phosphorus", report.getPhosphorus());
                    data.put("potassium", report.getPotassium());
                    data.put("status", report.getStatus());
                    data.put("notes", report.getNotes());

                    data.put(
                            "createdAt",
                            report.getCreatedAt() != null
                                    ? report.getCreatedAt().toString()
                                    : null
                    );

                    return ResponseEntity.ok(data);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/soil-reports/{id}/delete")
    public String deleteSoilReport(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (soilReportRepository.existsById(id)) {

            soilReportRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Soil report deleted successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Soil report not found."
            );
        }

        return "redirect:/admin/soil-reports";
    }

    // ==========================================
    // WEATHER MONITORING
    // ==========================================

    @GetMapping({"/weather", "/weather-monitoring"})
    public String weatherMonitoring() {
        return "admin/weather-monitoring";
    }

    // ==========================================
    // MANDI PRICES
    // ==========================================

    @GetMapping("/mandi-prices")
    public String mandiPrices() {
        return "admin/mandi-prices";
    }

    // ==========================================
    // CROP INFORMATION
    // ==========================================

    @GetMapping({"/crop-info", "/crop-information"})
    public String cropInformation() {
        return "admin/crop-information";
    }

    // ==========================================
    // MARKETPLACE MANAGEMENT
    // ==========================================

    @GetMapping({"/marketplace-management", "/marketplace"})
    public String marketplaceManagement(Model model) {

        List<Product> products = productRepository.findAll();

        products.sort(
                Comparator.comparing(
                        Product::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        long activeProducts = products.stream()
                .filter(Product::isAvailable)
                .count();

        long inactiveProducts = products.stream()
                .filter(product -> !product.isAvailable())
                .count();

        List<String> productCategories = products.stream()
                .map(Product::getCategory)
                .filter(category -> category != null && !category.isBlank())
                .distinct()
                .sorted()
                .toList();

        model.addAttribute("products", products);
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("activeProducts", activeProducts);
        model.addAttribute("pendingProducts", 0L);
        model.addAttribute("inactiveProducts", inactiveProducts);

        model.addAttribute(
                "totalSellers",
                userRepository.countByRole(User.Role.SELLER)
        );

        model.addAttribute("productCategories", productCategories);

        return "admin/marketplace-management";
    }

    // ==========================================
    // PRODUCT DETAILS API
    // ==========================================

    @GetMapping("/marketplace-management/{id}/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getProductData(
            @PathVariable Long id) {

        return productRepository.findById(id)
                .map(product -> {

                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("id", product.getId());
                    data.put("productName", product.getProductName());
                    data.put("description", product.getDescription());
                    data.put("category", product.getCategory());
                    data.put("price", product.getPrice());
                    data.put("quantity", product.getQuantity());
                    data.put("unit", product.getUnit());
                    data.put("location", product.getLocation());
                    data.put("imageUrl", product.getImageUrl());
                    data.put("available", product.isAvailable());

                    data.put(
                            "sellerName",
                            product.getSeller() != null
                                    ? product.getSeller().getFullName()
                                    : null
                    );

                    data.put(
                            "sellerEmail",
                            product.getSeller() != null
                                    ? product.getSeller().getEmail()
                                    : null
                    );

                    data.put(
                            "createdAt",
                            product.getCreatedAt() != null
                                    ? product.getCreatedAt().toString()
                                    : null
                    );

                    return ResponseEntity.ok(data);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ==========================================
    // ACTIVATE / DEACTIVATE PRODUCT
    // ==========================================

    @PostMapping("/marketplace-management/{id}/status")
    public String updateProductStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found."
            );

            return "redirect:/admin/marketplace-management";
        }

        if ("ACTIVE".equalsIgnoreCase(status)) {

            product.setAvailable(true);
            productRepository.save(product);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Product activated successfully."
            );

        } else if ("INACTIVE".equalsIgnoreCase(status)) {

            product.setAvailable(false);
            productRepository.save(product);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Product deactivated successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Invalid product status."
            );
        }

        return "redirect:/admin/marketplace-management";
    }

    // ==========================================
    // DELETE PRODUCT
    // ==========================================

    @PostMapping("/marketplace-management/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (productRepository.existsById(id)) {

            productRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Product deleted successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Product not found."
            );
        }

        return "redirect:/admin/marketplace-management";
    }

    // ==========================================
    // GOVERNMENT SCHEMES
    // ==========================================

    // This route is intentionally separate from
    // /admin/government-schemes.
    // GovernmentSchemeController handles that URL.

    @GetMapping("/schemes")
    public String governmentSchemes() {
        return "admin/government-schemes";
    }

    // ==========================================
    // AGRICULTURAL CONTENT
    // ==========================================

    @GetMapping({"/content", "/agricultural-content"})
    public String agriculturalContent() {
        return "admin/agricultural-content";
    }

    // ==========================================
    // ANNOUNCEMENTS MANAGEMENT
    // ==========================================

    @GetMapping("/announcements")
    public String announcements(Model model) {

        List<Announcement> announcements =
                announcementRepository.findAllByOrderByCreatedAtDesc();

        long published = announcements.stream()
                .filter(a -> "PUBLISHED".equalsIgnoreCase(a.getStatus()))
                .count();

        long scheduled = announcements.stream()
                .filter(a -> "SCHEDULED".equalsIgnoreCase(a.getStatus()))
                .count();

        long drafts = announcements.stream()
                .filter(a -> "DRAFT".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("announcements", announcements);
        model.addAttribute("totalAnnouncements", announcements.size());
        model.addAttribute("publishedAnnouncements", published);
        model.addAttribute("scheduledAnnouncements", scheduled);
        model.addAttribute("draftAnnouncements", drafts);

        return "admin/announcements";
    }

    // ==========================================
    // GET ANNOUNCEMENT DETAILS
    // ==========================================

    @GetMapping("/announcements/{id}/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAnnouncementData(
            @PathVariable Long id) {

        return announcementRepository.findById(id)
                .map(a -> {

                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("id", a.getId());
                    data.put("title", a.getTitle());
                    data.put("content", a.getContent());
                    data.put("category", a.getCategory());
                    data.put("status", a.getStatus());

                    data.put(
                            "publishAt",
                            a.getPublishAt() != null
                                    ? a.getPublishAt().toString()
                                    : null
                    );

                    data.put(
                            "createdAt",
                            a.getCreatedAt() != null
                                    ? a.getCreatedAt().toString()
                                    : null
                    );

                    data.put("createdBy", a.getCreatedBy());

                    return ResponseEntity.ok(data);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ==========================================
    // CREATE / UPDATE ANNOUNCEMENT
    // ==========================================

    @PostMapping("/announcements/save")
    public String saveAnnouncement(
            @ModelAttribute Announcement form,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (form.getTitle() == null || form.getTitle().isBlank()
                || form.getContent() == null || form.getContent().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter the announcement title and description."
            );

            return "redirect:/admin/announcements";
        }

        Announcement announcement;

        if (form.getId() != null) {

            announcement = announcementRepository.findById(form.getId())
                    .orElse(null);

            if (announcement == null) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Announcement not found."
                );

                return "redirect:/admin/announcements";
            }

        } else {

            announcement = new Announcement();

            announcement.setCreatedBy(
                    authentication != null
                            ? authentication.getName()
                            : "Administrator"
            );
        }

        announcement.setTitle(form.getTitle().trim());
        announcement.setContent(form.getContent().trim());

        announcement.setCategory(
                form.getCategory() == null || form.getCategory().isBlank()
                        ? "General"
                        : form.getCategory().trim()
        );

        String status = form.getStatus() == null
                ? "DRAFT"
                : form.getStatus().trim().toUpperCase();

        if (!List.of("DRAFT", "PUBLISHED", "SCHEDULED", "ARCHIVED")
                .contains(status)) {
            status = "DRAFT";
        }

        announcement.setStatus(status);
        announcement.setPublishAt(form.getPublishAt());

        announcementRepository.save(announcement);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                form.getId() == null
                        ? "Announcement created successfully."
                        : "Announcement updated successfully."
        );

        return "redirect:/admin/announcements";
    }

    // ==========================================
    // DELETE ANNOUNCEMENT
    // ==========================================

    @PostMapping("/announcements/{id}/delete")
    public String deleteAnnouncement(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (announcementRepository.existsById(id)) {

            announcementRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Announcement deleted successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Announcement not found."
            );
        }

        return "redirect:/admin/announcements";
    }

    // ==========================================
    // ANALYTICS & REPORTS
    // ==========================================

    @GetMapping("/platform-analytics")
    public String platformAnalytics() {
        return "admin/platform-analytics";
    }

    @GetMapping("/user-growth")
    public String userGrowthAnalytics() {
        return "admin/user-growth";
    }

    @GetMapping("/farmer-activity")
    public String farmerActivityReports() {
        return "admin/farmer-activity";
    }

    @GetMapping("/ai-usage")
    public String aiUsageStatistics() {
        return "admin/ai-usage";
    }

    @GetMapping("/system-reports")
    public String systemReports() {
        return "admin/system-reports";
    }

    // ==========================================
    // SYSTEM MANAGEMENT
    // ==========================================

    @GetMapping("/activity-logs")
    public String activityLogs() {
        return "admin/activity-logs";
    }

    @GetMapping({"/feedback", "/feedback-management"})
    public String feedbackManagement() {
        return "admin/feedback-management";
    }

    @GetMapping({"/support", "/support-complaints"})
    public String supportComplaints() {
        return "admin/support-complaints";
    }

    @GetMapping({"/settings", "/system-settings"})
    public String systemSettings() {
        return "admin/system-settings";
    }

    // ==========================================
    // ADMIN ACCOUNT
    // ==========================================

    @GetMapping("/admin-profile")
    public String adminProfile() {
        return "admin/admin-profile";
    }

    @GetMapping("/account-settings")
    public String accountSettings() {
        return "admin/account-settings";
    }

    // ==========================================
    // COMMON HELPER METHOD
    // ==========================================

    private void addUserRoleCounts(Model model) {

        model.addAttribute(
                "farmerCount",
                userRepository.countByRole(User.Role.FARMER)
        );

        model.addAttribute(
                "generalCount",
                userRepository.countByRole(User.Role.USER)
        );

        model.addAttribute(
                "adminCount",
                userRepository.countByRole(User.Role.ADMIN)
        );

        model.addAttribute(
                "expertCount",
                userRepository.countByRole(User.Role.AGRICULTURE_EXPERT)
        );

        model.addAttribute(
                "sellerCount",
                userRepository.countByRole(User.Role.SELLER)
        );

        model.addAttribute(
                "buyerCount",
                userRepository.countByRole(User.Role.BUYER)
        );
    }
}
