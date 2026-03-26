package com.chidinma.Public.Budget.Transparency.Platform.service;

import com.chidinma.Public.Budget.Transparency.Platform.dto.CreateProjectRequest;
import com.chidinma.Public.Budget.Transparency.Platform.dto.MilestoneResponse;
import com.chidinma.Public.Budget.Transparency.Platform.dto.ProjectDetailResponse;
import com.chidinma.Public.Budget.Transparency.Platform.dto.ProjectTrackingDashboard;
import com.chidinma.Public.Budget.Transparency.Platform.entity.GovernmentProject;
import com.chidinma.Public.Budget.Transparency.Platform.entity.Ministry;
import com.chidinma.Public.Budget.Transparency.Platform.enums.ProjectStatus;
import com.chidinma.Public.Budget.Transparency.Platform.repository.GovernmentProjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final GovernmentProjectRepository projectRepository;
    private final MinistryRepository ministryRepository;
    private final ProjectMilestoneRepository milestoneRepository;

    public ProjectService(GovernmentProjectRepository projectRepository,
                          MinistryRepository ministryRepository,
                          ProjectMilestoneRepository milestoneRepository) {
        this.projectRepository = projectRepository;
        this.ministryRepository = ministryRepository;
        this.milestoneRepository = milestoneRepository;
    }

    @Transactional
    public ProjectDetailResponse createProject(CreateProjectRequest request) {
        Ministry ministry = ministryRepository.findById(request.getMinistryId())
                .orElseThrow(() -> new RuntimeException("Ministry not found"));

        GovernmentProject project = GovernmentProject.builder()
                .ministry(ministry)
                .projectCode(request.getProjectCode())
                .projectName(request.getProjectName())
                .description(request.getDescription())
                .location(request.getLocation())
                .contractorName(request.getContractorName())
                .startDate(request.getStartDate())
                .expectedCompletionDate(request.getExpectedCompletionDate())
                .budgetAllocation(request.getBudgetAllocation())
                .amountSpent(BigDecimal.ZERO)
                .amountReleased(BigDecimal.ZERO)
                .completionPercentage(BigDecimal.ZERO)
                .status(ProjectStatus.NOT_STARTED)
                .procurementMethod(request.getProcurementMethod())
                .build();

        GovernmentProject saved = projectRepository.save(project);
        return mapToDetailResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "projects", allEntries = true)
    public void updateProjectStatus(Long projectId, ProjectStatus newStatus, BigDecimal spentAmount) {
        GovernmentProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        project.setStatus(newStatus);

        if (spentAmount != null) {
            project.setAmountSpent(project.getAmountSpent().add(spentAmount));
        }

        // Calculate completion percentage
        if (project.getBudgetAllocation() != null &&
                project.getBudgetAllocation().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal percent = project.getAmountSpent()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(project.getBudgetAllocation(), 2, RoundingMode.HALF_UP);
            project.setCompletionPercentage(percent);
        }

        if (newStatus == ProjectStatus.COMPLETED) {
            project.setActualCompletionDate(LocalDate.now());
        }

        project.setLastUpdated(LocalDate.now().atStartOfDay());
        projectRepository.save(project);
    }

    @Cacheable(value = "projects", key = "#ministryId")
    public List<ProjectDetailResponse> getProjectsByMinistry(Long ministryId) {
        return projectRepository.findByMinistryId(ministryId).stream()
                .map(this::mapToDetailResponse)
                .collect(Collectors.toList());
    }

    public ProjectTrackingDashboard getProjectDashboard(Long ministryId) {
        List<GovernmentProject> projects;
        if (ministryId != null) {
            projects = projectRepository.findByMinistryId(ministryId);
        } else {
            projects = projectRepository.findAll();
        }

        long total = projects.size();
        long completed = projects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();
        long delayed = projects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS &&
                        p.getExpectedCompletionDate().isBefore(LocalDate.now()))
                .count();
        long suspended = projects.stream().filter(p -> p.getStatus() == ProjectStatus.SUSPENDED).count();

        BigDecimal totalBudget = projects.stream()
                .map(GovernmentProject::getBudgetAllocation)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSpent = projects.stream()
                .map(GovernmentProject::getAmountSpent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Critical projects: delayed AND over budget
        List<ProjectDetailResponse> critical = projects.stream()
                .filter(p -> {
                    boolean isDelayed = p.getStatus() == ProjectStatus.IN_PROGRESS &&
                            p.getExpectedCompletionDate().isBefore(LocalDate.now());
                    boolean isOverBudget = p.getBudgetAllocation() != null &&
                            p.getAmountSpent().compareTo(p.getBudgetAllocation()) > 0;
                    return isDelayed || isOverBudget;
                })
                .map(this::mapToDetailResponse)
                .limit(10)
                .collect(Collectors.toList());

        return ProjectTrackingDashboard.builder()
                .totalProjects(total)
                .completedProjects(completed)
                .delayedProjects(delayed)
                .suspendedProjects(suspended)
                .totalBudgetAllocated(totalBudget)
                .totalAmountSpent(totalSpent)
                .criticalProjects(critical)
                .build();
    }

    private ProjectDetailResponse mapToDetailResponse(GovernmentProject p) {
        String riskLevel = calculateRiskLevel(p);

        List<MilestoneResponse> milestones = p.getMilestones().stream()
                .map(m -> {
                    String status;
                    if (m.isCompleted()) {
                        status = "COMPLETED";
                    } else if (m.getExpectedDate().isBefore(LocalDate.now())) {
                        status = "DELAYED";
                    } else {
                        status = "ON_TRACK";
                    }

                    return MilestoneResponse.builder()
                            .milestoneName(m.getMilestoneName())
                            .expectedDate(m.getExpectedDate())
                            .actualDate(m.getActualDate())
                            .completed(m.isCompleted())
                            .status(status)
                            .build();
                })
                .collect(Collectors.toList());

        return ProjectDetailResponse.builder()
                .id(p.getId())
                .projectCode(p.getProjectCode())
                .projectName(p.getProjectName())
                .ministryName(p.getMinistry().getMinistryName())
                .description(p.getDescription())
                .location(p.getLocation())
                .contractorName(p.getContractorName())
                .status(p.getStatus().name())
                .startDate(p.getStartDate())
                .expectedCompletionDate(p.getExpectedCompletionDate())
                .actualCompletionDate(p.getActualCompletionDate())
                .budgetAllocation(p.getBudgetAllocation())
                .amountSpent(p.getAmountSpent())
                .completionPercentage(p.getCompletionPercentage())
                .milestones(milestones)
                .riskLevel(riskLevel)
                .build();
    }

    private String calculateRiskLevel(GovernmentProject p) {
        if (p.getStatus() == ProjectStatus.SUSPENDED || p.getStatus() == ProjectStatus.CANCELLED) {
            return "CRITICAL";
        }

        boolean delayed = p.getStatus() == ProjectStatus.IN_PROGRESS &&
                p.getExpectedCompletionDate().isBefore(LocalDate.now());
        boolean overBudget = p.getBudgetAllocation() != null &&
                p.getAmountSpent().compareTo(p.getBudgetAllocation().multiply(new BigDecimal("1.1"))) > 0;

        if (delayed && overBudget) return "HIGH";
        if (delayed || overBudget) return "MEDIUM";
        return "LOW";
    }
}
