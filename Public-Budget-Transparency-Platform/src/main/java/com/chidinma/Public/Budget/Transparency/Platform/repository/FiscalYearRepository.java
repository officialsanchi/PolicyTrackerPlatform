package com.chidinma.Public.Budget.Transparency.Platform.repository;

import com.chidinma.Public.Budget.Transparency.Platform.entity.FiscalYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface FiscalYearRepository extends JpaRepository<FiscalYear, Long> {

    Optional<FiscalYear> findByGovernmentTierIdAndYearLabel(Long tierId, String year);

    List<FiscalYear> findByGovernmentTierIdOrderByYearLabelDesc(Long tierId);

    @Query("SELECT fy FROM FiscalYear fy WHERE fy.governmentTier.id = :tierId AND fy.status = 'ACTIVE'")
    Optional<FiscalYear> findActiveByTier(@Param("tierId") Long tierId);
}
