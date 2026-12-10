
package com.agron.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin/admin-dashboard";
    }

    // ==========================================
    // USER MANAGEMENT
    // ==========================================

    @GetMapping("/all-users")
    public String allUsers() {
        return "admin/all-users";
    }

    @GetMapping("/farmers")
    public String manageFarmers() {
        return "admin/farmers";
    }

    @GetMapping("/general-users")
    public String manageGeneralUsers() {
        return "admin/general-users";
    }

    @GetMapping("/administrators")
    public String manageAdministrators() {
        return "admin/administrators";
    }

    @GetMapping("/user-verification")
    public String userVerification() {
        return "admin/user-verification";
    }

    @GetMapping("/blocked-users")
    public String blockedUsers() {
        return "admin/blocked-users";
    }

    // ==========================================
    // AGRICULTURE MANAGEMENT
    // ==========================================

    @GetMapping("/disease-reports")
    public String diseaseReports() {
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

}
