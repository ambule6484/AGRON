
package com.agron.repository;

import com.agron.entity.GovernmentScheme;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GovernmentSchemeRepository
        extends JpaRepository<GovernmentScheme, Long> {

    // Find schemes by status
    List<GovernmentScheme> findByStatusIgnoreCase(String status);

    // Count schemes by status
    long countByStatusIgnoreCase(String status);

    // Find schemes by category
    List<GovernmentScheme> findByCategoryIgnoreCase(String category);

    // Find schemes by name
    List<GovernmentScheme> findByNameContainingIgnoreCase(String name);

    // Find schemes by department
    List<GovernmentScheme> findByDepartmentContainingIgnoreCase(
            String department);

    // Find schemes by status and category
    List<GovernmentScheme> findByStatusIgnoreCaseAndCategoryIgnoreCase(
            String status, String category);

    // Find schemes by name and status
    List<GovernmentScheme> findByNameContainingIgnoreCaseAndStatusIgnoreCase(
            String name, String status);

    // Search schemes by name, category or department
    List<GovernmentScheme>
    findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
            String name,
            String category,
            String department);
}
