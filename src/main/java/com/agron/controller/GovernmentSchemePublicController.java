
package com.agron.controller;

import com.agron.entity.GovernmentScheme;
import com.agron.service.GovernmentSchemeService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/government-schemes")
public class GovernmentSchemePublicController {

    private final GovernmentSchemeService schemeService;

    public GovernmentSchemePublicController(
            GovernmentSchemeService schemeService) {
        this.schemeService = schemeService;
    }

    // Display all active government schemes
    @GetMapping
    public String showGovernmentSchemes(Model model) {

        List<GovernmentScheme> schemes = schemeService.getActiveSchemes();

        model.addAttribute("schemes", schemes);
        model.addAttribute("totalSchemes", schemes.size());

        return "farmer/government-schemes";
    }

    // View individual scheme details
    @GetMapping("/{id}")
    public String viewScheme(
            @PathVariable Long id,
            Model model) {

        GovernmentScheme scheme = schemeService.getSchemeById(id);

        // Do not display inactive schemes publicly
        if (!"ACTIVE".equalsIgnoreCase(scheme.getStatus())) {
            return "redirect:/government-schemes";
        }

        model.addAttribute("scheme", scheme);

        return "farmer/government-scheme-details";
    }

    // Search active schemes by name
    @GetMapping("/search")
    public String searchSchemes(
            @RequestParam(required = false) String keyword,
            Model model) {

        List<GovernmentScheme> schemes = schemeService.searchSchemes(keyword)
                .stream()
                .filter(scheme -> "ACTIVE".equalsIgnoreCase(scheme.getStatus()))
                .toList();

        model.addAttribute("schemes", schemes);
        model.addAttribute("totalSchemes", schemes.size());
        model.addAttribute("keyword", keyword);

        return "farmer/government-schemes";
    }

    // Filter active schemes by category
    @GetMapping("/category/{category}")
    public String filterByCategory(
            @PathVariable String category,
            Model model) {

        List<GovernmentScheme> schemes = schemeService
                .getSchemesByCategory(category)
                .stream()
                .filter(scheme -> "ACTIVE".equalsIgnoreCase(scheme.getStatus()))
                .toList();

        model.addAttribute("schemes", schemes);
        model.addAttribute("totalSchemes", schemes.size());
        model.addAttribute("selectedCategory", category);

        return "farmer/government-schemes";
    }
}
