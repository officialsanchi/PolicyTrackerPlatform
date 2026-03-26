package com.chidinma.Public.Budget.Transparency.Platform.repository;

import com.chidinma.Public.Budget.Transparency.Platform.entity.GovernmentProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface GovernmentProjectRepository extends JpaRepository<GovernmentProject, Long> {
    List<GovernmentProject> findByMinistryId(Long ministryId);

    @Query("SELECT p.status, COUNT(p) FROM GovernmentProject p WHERE p.ministry.id = :ministryId GROUP BY p.status")
    List<Object[]> countByStatusForMinistry(@Param("ministryId") Long ministryId);

    @Query("SELECT p FROM GovernmentProject p WHERE p.status = 'IN_PROGRESS' " +
            "AND p.expectedCompletionDate < CURRENT_DATE")
    List<GovernmentProject> findDelayedProjects();

    @Query("SELECT p FROM GovernmentProject p WHERE " +
            "(p.amountSpent / p.budgetAllocation) > 1.1 AND p.status != 'COMPLETED'")
    List<GovernmentProject> findOverBudgetProjects();
}
