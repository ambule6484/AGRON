
package com.agron.repository;

import com.agron.entity.DiseaseReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseReportRepository extends JpaRepository<DiseaseReport, Long> {

    // Fetch all disease reports (latest first)
    List<DiseaseReport> findAllByOrderBySubmittedAtDesc();

    // Count reports by status
    long countByStatusIgnoreCase(String status);

    // Count reports by severity
    long countBySeverityIgnoreCase(String severity);

    // Fetch reports by status
    List<DiseaseReport> findByStatusIgnoreCase(String status);

    // Fetch reports by severity
    List<DiseaseReport> findBySeverityIgnoreCase(String severity);

    // Fetch reports by crop name
    List<DiseaseReport> findByCropNameContainingIgnoreCase(String cropName);

    // Fetch reports by disease name
    List<DiseaseReport> findByDiseaseNameContainingIgnoreCase(String diseaseName);

    // Fetch reports by farmer name
    List<DiseaseReport> findByFarmerNameContainingIgnoreCase(String farmerName);

    // Fetch reports by location
    List<DiseaseReport> findByLocationContainingIgnoreCase(String location);

    // Fetch latest five reports
    List<DiseaseReport> findTop5ByOrderBySubmittedAtDesc();
}
