
package com.agron.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/farmer")
@PreAuthorize("hasRole('FARMER')")
public class FarmerController {

    // Farmer Dashboard
    @GetMapping("/dashboard")
    public String farmerDashboard() {
        return "farmer/farmer-dashboard";
    }
}
