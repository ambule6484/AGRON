
package com.agron.repository;

import com.agron.entity.AgricultureExpert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgricultureExpertRepository extends JpaRepository<AgricultureExpert, Long> {

    // Find expert by email
    Optional<AgricultureExpert> findByEmail(String email);

    // Find experts by specialization
    List<AgricultureExpert> findBySpecializationContainingIgnoreCase(String specialization);

    // Find available experts
    List<AgricultureExpert> findByAvailableTrue();

    // Find experts by location
    List<AgricultureExpert> findByLocationContainingIgnoreCase(String location);

    // Find experts by consultation mode
    List<AgricultureExpert> findByConsultationModeIgnoreCase(String consultationMode);

    // Check whether email already exists
    boolean existsByEmail(String email);
}
