
package com.agron.service;

import com.agron.entity.GovernmentScheme;
import com.agron.repository.GovernmentSchemeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GovernmentSchemeService {

    private final GovernmentSchemeRepository schemeRepository;

    public GovernmentSchemeService(
            GovernmentSchemeRepository schemeRepository) {
        this.schemeRepository = schemeRepository;
    }

    // Get all government schemes
    @Transactional(readOnly = true)
    public List<GovernmentScheme> getAllSchemes() {
        return schemeRepository.findAll();
    }

    // Get only active schemes
    @Transactional(readOnly = true)
    public List<GovernmentScheme> getActiveSchemes() {
        return schemeRepository.findByStatusIgnoreCase("ACTIVE");
    }

    // Get only inactive schemes
    @Transactional(readOnly = true)
    public List<GovernmentScheme> getInactiveSchemes() {
        return schemeRepository.findByStatusIgnoreCase("INACTIVE");
    }

    // Get scheme by ID
    @Transactional(readOnly = true)
    public GovernmentScheme getSchemeById(Long id) {
        return schemeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Government scheme not found with ID: " + id));
    }

    // Save or update scheme
    public GovernmentScheme saveScheme(GovernmentScheme scheme) {
        if (scheme == null) {
            throw new IllegalArgumentException(
                    "Government scheme cannot be null.");
        }

        return schemeRepository.save(scheme);
    }

    // Delete scheme
    public void deleteScheme(Long id) {
        GovernmentScheme scheme = getSchemeById(id);
        schemeRepository.delete(scheme);
    }

    // Search schemes by name
    @Transactional(readOnly = true)
    public List<GovernmentScheme> searchSchemes(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllSchemes();
        }

        return schemeRepository.findByNameContainingIgnoreCase(
                keyword.trim());
    }

    // Search active schemes by keyword
    @Transactional(readOnly = true)
    public List<GovernmentScheme> searchActiveSchemes(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getActiveSchemes();
        }

        return schemeRepository
                .findByNameContainingIgnoreCaseAndStatusIgnoreCase(
                        keyword.trim(), "ACTIVE");
    }

    // Filter schemes by category
    @Transactional(readOnly = true)
    public List<GovernmentScheme> getSchemesByCategory(String category) {

        if (category == null || category.isBlank()) {
            return getAllSchemes();
        }

        return schemeRepository.findByCategoryIgnoreCase(
                category.trim());
    }

    // Get schemes by department
    @Transactional(readOnly = true)
    public List<GovernmentScheme> getSchemesByDepartment(
            String department) {

        if (department == null || department.isBlank()) {
            return getAllSchemes();
        }

        return schemeRepository.findByDepartmentContainingIgnoreCase(
                department.trim());
    }

    // Search by name, category or department
    @Transactional(readOnly = true)
    public List<GovernmentScheme> searchSchemesEverywhere(
            String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllSchemes();
        }

        String searchKeyword = keyword.trim();

        return schemeRepository
                .findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                        searchKeyword,
                        searchKeyword,
                        searchKeyword);
    }

    // Get total scheme count
    @Transactional(readOnly = true)
    public long getTotalSchemes() {
        return schemeRepository.count();
    }

    // Get active scheme count
    @Transactional(readOnly = true)
    public long getActiveSchemeCount() {
        return schemeRepository.countByStatusIgnoreCase("ACTIVE");
    }

    // Get inactive scheme count
    @Transactional(readOnly = true)
    public long getInactiveSchemeCount() {
        return schemeRepository.countByStatusIgnoreCase("INACTIVE");
    }
}
