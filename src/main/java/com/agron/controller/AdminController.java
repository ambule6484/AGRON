
package com.agron.controller;

import com.agron.entity.User;
import com.agron.entity.DiseaseReport;
import com.agron.repository.UserRepository;
import com.agron.repository.DiseaseReportRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final DiseaseReportRepository diseaseReportRepository;

    @Autowired
    public AdminController(
            UserRepository userRepository,
            DiseaseReportRepository diseaseReportRepository) {

        this.userRepository = userRepository;
        this.diseaseReportRepository = diseaseReportRepository;
    }

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute("totalUsers", userRepository.count());

        model.addAttribute("farmerCount",
                userRepository.countByRole(User.Role.FARMER));

        model.addAttribute("generalCount",
                userRepository.countByRole(User.Role.USER));

        model.addAttribute("adminCount",
                userRepository.countByRole(User.Role.ADMIN));

        model.addAttribute("expertCount",
                userRepository.countByRole(User.Role.AGRICULTURE_EXPERT));

        model.addAttribute("sellerCount",
                userRepository.countByRole(User.Role.SELLER));

        model.addAttribute("buyerCount",
                userRepository.countByRole(User.Role.BUYER));

        model.addAttribute("activeUsers",
                userRepository.countByEnabledTrue());

        model.addAttribute("blockedUsers",
                userRepository.countByEnabledFalse());

        List<User> recentUsers =
                userRepository.findTop5ByOrderByCreatedAtDesc();

        model.addAttribute("recentUsers", recentUsers);

        return "admin/admin-dashboard";
    }


    // ==========================================
    // ALL USERS MANAGEMENT
    // ==========================================

    @GetMapping("/all-users")
    public String allUsers(Model model) {

        List<User> users =
                userRepository.findAllByOrderByCreatedAtDesc();

        model.addAttribute("users", users);
        model.addAttribute("totalUsers", users.size());

        addUserRoleCounts(model);

        model.addAttribute("activeUsers",
                userRepository.countByEnabledTrue());

        model.addAttribute("blockedUsers",
                userRepository.countByEnabledFalse());

        return "admin/all-users";
    }


    // ==========================================
    // FARMER MANAGEMENT
    // ==========================================

    @GetMapping("/farmers")
    public String manageFarmers(Model model) {

        List<User> farmers =
                userRepository.findByRole(User.Role.FARMER);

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

        model.addAttribute("activeUsers",
                userRepository.countByEnabledTrue());

        model.addAttribute("blockedUsers",
                userRepository.countByEnabledFalse());

        return "admin/farmers";
    }


    // Block Farmer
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


    // Unblock Farmer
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

        model.addAttribute("users",
                userRepository.findByRole(User.Role.USER));

        return "admin/general-users";
    }


    // ==========================================
    // ADMINISTRATOR MANAGEMENT
    // ==========================================

    @GetMapping("/administrators")
    public String manageAdministrators(Model model) {

        model.addAttribute("users",
                userRepository.findByRole(User.Role.ADMIN));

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

        model.addAttribute("users", users);
        model.addAttribute("totalBlockedUsers", users.size());

        return "admin/blocked-users";
    }


    // ==========================================
    // AGRICULTURE MANAGEMENT
    // ==========================================

    // Disease Reports - Actual Database Values
    @GetMapping("/disease-reports")
    public String diseaseReports(Model model) {

        // Fetch all disease reports from database
        List<DiseaseReport> reports =
                diseaseReportRepository.findAllByOrderBySubmittedAtDesc();

        // Total reports
        model.addAttribute("reports", reports);
        model.addAttribute("totalReports", reports.size());

        // Pending reports
        long pendingReports = reports.stream()
                .filter(report -> "PENDING".equalsIgnoreCase(report.getStatus()))
                .count();

        model.addAttribute("pendingReports", pendingReports);

        // High severity reports
        long highSeverityReports = reports.stream()
                .filter(report -> "HIGH".equalsIgnoreCase(report.getSeverity())
                        || "CRITICAL".equalsIgnoreCase(report.getSeverity()))
                .count();

        model.addAttribute("highSeverityReports", highSeverityReports);

        // Reviewed reports
        long reviewedReports = reports.stream()
                .filter(report -> "REVIEWED".equalsIgnoreCase(report.getStatus())
                        || "RESOLVED".equalsIgnoreCase(report.getStatus()))
                .count();

        model.addAttribute("reviewedReports", reviewedReports);

        // Unique crop names for filter dropdown
        List<String> cropTypes = reports.stream()
                .map(DiseaseReport::getCropName)
                .filter(cropName -> cropName != null && !cropName.isBlank())
                .distinct()
                .sorted()
                .toList();

        model.addAttribute("cropTypes", cropTypes);

        return "admin/disease-reports";
    }


    @GetMapping("/soil-reports")
    public String soilReports() {
        return "admin/soil-reports";
    }

    @GetMapping("/weather")
    public String weatherMonitoring() {
        return "admin/weather-monitoring";
    }

    @GetMapping("/mandi-prices")
    public String mandiPrices() {
        return "admin/mandi-prices";
    }

    @GetMapping("/crop-info")
    public String cropInformation() {
        return "admin/crop-information";
    }


    // ==========================================
    // PLATFORM MANAGEMENT
    // ==========================================

    @GetMapping("/marketplace")
    public String marketplaceManagement() {
        return "admin/marketplace-management";
    }

    @GetMapping("/schemes")
    public String governmentSchemes() {
        return "admin/government-schemes";
    }

    @GetMapping("/content")
    public String agriculturalContent() {
        return "admin/agricultural-content";
    }

    @GetMapping("/announcements")
    public String announcements() {
        return "admin/announcements";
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

    @GetMapping("/feedback")
    public String feedbackManagement() {
        return "admin/feedback-management";
    }

    @GetMapping("/support")
    public String supportComplaints() {
        return "admin/support-complaints";
    }

    @GetMapping("/settings")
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

        model.addAttribute("farmerCount",
                userRepository.countByRole(User.Role.FARMER));

        model.addAttribute("generalCount",
                userRepository.countByRole(User.Role.USER));

        model.addAttribute("adminCount",
                userRepository.countByRole(User.Role.ADMIN));

        model.addAttribute("expertCount",
                userRepository.countByRole(User.Role.AGRICULTURE_EXPERT));

        model.addAttribute("sellerCount",
                userRepository.countByRole(User.Role.SELLER));

        model.addAttribute("buyerCount",
                userRepository.countByRole(User.Role.BUYER));
    }

}
