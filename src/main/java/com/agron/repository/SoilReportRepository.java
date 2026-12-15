
package com.agron.repository;

import com.agron.entity.SoilReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SoilReportRepository extends JpaRepository<SoilReport, Long> {

    List<SoilReport> findAllByOrderByCreatedAtDesc();

    long countByStatusIgnoreCase(String status);

    @Query("""
        SELECT COUNT(DISTINCT s.farmerEmail)
        FROM SoilReport s
        WHERE s.farmerEmail IS NOT NULL
        AND s.farmerEmail <> ''
    """)
    long countUniqueFarmersSubmitted();

}
