
package com.agron.controller;

import com.agron.entity.GovernmentScheme;
import com.agron.service.GovernmentSchemeService;
import com.agron.service.GovernmentSchemeApiService;
import com.agron.service.GroqSchemeSearchService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin/government-schemes")
@PreAuthorize("hasRole('ADMIN')")
public class GovernmentSchemeController {

    private static final Logger logger =
            LoggerFactory.getLogger(GovernmentSchemeController.class);

    private final GovernmentSchemeService schemeService;
    private final GovernmentSchemeApiService apiService;
    private final GroqSchemeSearchService groqSchemeSearchService;

    public GovernmentSchemeController(
            GovernmentSchemeService schemeService,
            GovernmentSchemeApiService apiService,
            GroqSchemeSearchService groqSchemeSearchService) {

        this.schemeService = schemeService;
        this.apiService = apiService;
        this.groqSchemeSearchService = groqSchemeSearchService;
    }

    // Display all government schemes
    @GetMapping
    public String showSchemes(Model model) {

        List<GovernmentScheme> schemes = schemeService.getAllSchemes();

        model.addAttribute("schemes", schemes);
        model.addAttribute("totalSchemes", schemeService.getTotalSchemes());
        model.addAttribute("activeSchemes", schemeService.getActiveSchemeCount());
        model.addAttribute("inactiveSchemes", schemeService.getInactiveSchemeCount());

        Set<String> categories = new LinkedHashSet<>();

        for (GovernmentScheme scheme : schemes) {
            if (scheme.getCategory() != null
                    && !scheme.getCategory().isBlank()) {
                categories.add(scheme.getCategory());
            }
        }

        model.addAttribute("schemeCategories", categories);

        return "admin/government-schemes";
    }

    // Search schemes in the database
    @GetMapping("/search")
    @ResponseBody
    public ResponseEntity<List<GovernmentScheme>> searchSchemes(
            @RequestParam(required = false) String keyword) {

        return ResponseEntity.ok(
                schemeService.searchSchemesEverywhere(keyword));
    }

    // Groq-powered scheme search
    @GetMapping("/ai-search")
    @ResponseBody
    public ResponseEntity<String> aiSearchSchemes(
            @RequestParam String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Please enter a scheme search keyword.");
        }

        try {
            String result =
                    groqSchemeSearchService.searchAndExplainSchemes(keyword.trim());

            return ResponseEntity.ok(result);

        } catch (Exception exception) {

            logger.error("Groq scheme search failed: {}",
                    exception.getMessage(), exception);

            return ResponseEntity.internalServerError()
                    .body("Unable to search schemes using AI right now. Please try again.");
        }
    }

    // Save or update scheme
    @PostMapping("/save")
    public String saveScheme(
            @ModelAttribute GovernmentScheme scheme,
            RedirectAttributes redirectAttributes) {

        try {
            schemeService.saveScheme(scheme);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Government scheme saved successfully!");

        } catch (Exception exception) {

            logger.error("Unable to save government scheme.",
                    exception);

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to save government scheme. Please check the details.");
        }

        return "redirect:/admin/government-schemes";
    }

    // Get scheme details in JSON format
    @GetMapping("/{id}/data")
    @ResponseBody
    public ResponseEntity<GovernmentScheme> getSchemeData(
            @PathVariable Long id) {

        return ResponseEntity.ok(schemeService.getSchemeById(id));
    }

    // Delete scheme
    @PostMapping("/{id}/delete")
    public String deleteScheme(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            schemeService.deleteScheme(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Government scheme deleted successfully!");

        } catch (Exception exception) {

            logger.error("Unable to delete government scheme ID: {}",
                    id, exception);

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to delete government scheme.");
        }

        return "redirect:/admin/government-schemes";
    }

    // Synchronize schemes from configured government API
    @PostMapping("/sync")
    public String syncSchemes(
            RedirectAttributes redirectAttributes) {

        try {
            int count = apiService.syncGovernmentSchemes();

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    count + " government schemes synchronized successfully.");

        } catch (Exception exception) {

            logger.error("Government scheme synchronization failed.",
                    exception);

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to synchronize schemes. Check API configuration and try again.");
        }

        return "redirect:/admin/government-schemes";
    }
}
