
package com.agron.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/expert")
public class AgricultureExpertController {

    // Agriculture Expert Dashboard
    @GetMapping("/dashboard")
    public String dashboard() {
        return "expert/dashboard";
    }

    // Farmer Queries
    @GetMapping("/farmer-queries")
    public String farmerQueries() {
        return "expert/farmer-queries";
    }

    // Crop Advisory
    @GetMapping("/crop-advisory")
    public String cropAdvisory() {
        return "expert/crop-advisory";
    }

    // Disease Queries
    @GetMapping("/disease-queries")
    public String diseaseQueries() {
        return "expert/disease-queries";
    }

    // Soil Reports
    @GetMapping("/soil-reports")
    public String soilReports() {
        return "expert/soil-reports";
    }

    // Disease Analysis
    @GetMapping("/disease-analysis")
    public String diseaseAnalysis() {
        return "expert/disease-analysis";
    }

    // Expert Activity History
    @GetMapping("/expert-history")
    public String expertHistory() {
        return "expert/expert-history";
    }

    // Expert Profile
    @GetMapping("/profile")
    public String profile() {
        return "expert/profile";
    }

}
