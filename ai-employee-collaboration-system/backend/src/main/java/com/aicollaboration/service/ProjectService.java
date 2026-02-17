package com.aicollaboration.service;

import com.aicollaboration.entity.Project;
import com.aicollaboration.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public Optional<Project> findById(UUID id) {
        return projectRepository.findById(id);
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public List<Project> findByCustomerId(UUID customerId) {
        return projectRepository.findByCustomerId(customerId);
    }

    public List<Project> findByStatus(String status) {
        return projectRepository.findByStatus(status);
    }

    public List<Project> searchByName(String name) {
        return projectRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Project> findByStatusOrderedByDate(String status) {
        return projectRepository.findByStatusOrderByUpdatedAtDesc(status);
    }

    @Transactional
    public Project save(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public Project create(Project project) {
        if (project.getId() == null) {
            project.setId(UUID.randomUUID());
        }
        return projectRepository.save(project);
    }

    @Transactional
    public Optional<Project> update(UUID id, Project updatedProject) {
        return projectRepository.findById(id).map(existing -> {
            if (updatedProject.getName() != null) existing.setName(updatedProject.getName());
            if (updatedProject.getCode() != null) existing.setCode(updatedProject.getCode());
            if (updatedProject.getCustomerId() != null) existing.setCustomerId(updatedProject.getCustomerId());
            if (updatedProject.getStatus() != null) existing.setStatus(updatedProject.getStatus());
            if (updatedProject.getStage() != null) existing.setStage(updatedProject.getStage());
            if (updatedProject.getEstimatedValue() != null) existing.setEstimatedValue(updatedProject.getEstimatedValue());
            if (updatedProject.getContractValue() != null) existing.setContractValue(updatedProject.getContractValue());
            if (updatedProject.getBidDeadline() != null) existing.setBidDeadline(updatedProject.getBidDeadline());
            if (updatedProject.getContractDate() != null) existing.setContractDate(updatedProject.getContractDate());
            if (updatedProject.getDescription() != null) existing.setDescription(updatedProject.getDescription());
            if (updatedProject.getRequirements() != null) existing.setRequirements(updatedProject.getRequirements());
            if (updatedProject.getTechStack() != null) existing.setTechStack(updatedProject.getTechStack());
            if (updatedProject.getRiskAssessment() != null) existing.setRiskAssessment(updatedProject.getRiskAssessment());
            if (updatedProject.getTags() != null) existing.setTags(updatedProject.getTags());
            return projectRepository.save(existing);
        });
    }

    @Transactional
    public Optional<Project> updateStatus(UUID id, String status) {
        return projectRepository.findById(id).map(project -> {
            project.setStatus(status);
            return projectRepository.save(project);
        });
    }

    @Transactional
    public Optional<Project> updateStage(UUID id, String stage) {
        return projectRepository.findById(id).map(project -> {
            project.setStage(stage);
            return projectRepository.save(project);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        projectRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (projectRepository.existsById(id)) {
            projectRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return projectRepository.existsById(id);
    }

    public long count() {
        return projectRepository.count();
    }

    public List<Project> findActiveProjects() {
        return projectRepository.findByStatusOrderByUpdatedAtDesc("EXECUTION");
    }

    public List<Project> findCompletedProjects() {
        return projectRepository.findByStatus("COMPLETED");
    }

    public List<Project> findOpportunities() {
        return projectRepository.findByStatusOrderByUpdatedAtDesc("OPPORTUNITY");
    }
}
