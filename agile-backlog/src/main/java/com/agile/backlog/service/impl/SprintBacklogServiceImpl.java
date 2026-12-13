package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.Project;
import com.agile.backlog.model.SprintBacklog;
import com.agile.backlog.model.UserStory;
import com.agile.backlog.repository.ProjectRepository;
import com.agile.backlog.repository.SprintBacklogRepository;
import com.agile.backlog.repository.UserStoryRepository;
import com.agile.backlog.service.SprintBacklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;

    public SprintBacklogServiceImpl(SprintBacklogRepository sprintBacklogRepository,
                                    ProjectRepository projectRepository,
                                    UserStoryRepository userStoryRepository) {
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
    }

    @Override
    public SprintBacklog create(Long projectId, SprintBacklog sprint) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projectId));
        validate(sprint);

        sprint.setId(null);
        sprint.setProject(project);
        return sprintBacklogRepository.save(sprint);
    }

    @Override
    @Transactional(readOnly = true)
    public SprintBacklog findById(Long id) {
        return sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SprintBacklog", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklog> findByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Projet", projectId);
        }
        return sprintBacklogRepository.findByProjectId(projectId);
    }

    @Override
    public SprintBacklog update(Long id, SprintBacklog data) {
        SprintBacklog sprint = findById(id);
        validate(data);

        sprint.setNom(data.getNom());
        sprint.setObjectif(data.getObjectif());
        sprint.setDateDebut(data.getDateDebut());
        sprint.setDateFin(data.getDateFin());
        return sprintBacklogRepository.save(sprint);
    }

    @Override
    public SprintBacklog addUserStory(Long sprintId, Long userStoryId) {
        SprintBacklog sprint = findById(sprintId);
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", userStoryId));

        // La User Story doit venir du Product Backlog du même projet.
        Long backlogDuSprint = sprint.getProject().getProductBacklog().getId();
        Long backlogDeLaStory = userStory.getEpic().getProductBacklog().getId();
        if (!backlogDuSprint.equals(backlogDeLaStory)) {
            throw new BusinessRuleException("La User Story " + userStoryId
                    + " n'appartient pas au Product Backlog de ce projet");
        }

        SprintBacklog sprintActuel = userStory.getSprintBacklog();
        if (sprintActuel != null) {
            if (sprintActuel.getId().equals(sprintId)) {
                return sprint; // déjà dans ce sprint : rien à faire
            }
            throw new BusinessRuleException("La User Story " + userStoryId
                    + " est déjà sélectionnée dans le sprint " + sprintActuel.getId());
        }

        sprint.addUserStory(userStory);
        return sprintBacklogRepository.save(sprint);
    }

    @Override
    public SprintBacklog removeUserStory(Long sprintId, Long userStoryId) {
        SprintBacklog sprint = findById(sprintId);
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", userStoryId));

        if (userStory.getSprintBacklog() == null || !userStory.getSprintBacklog().getId().equals(sprintId)) {
            throw new BusinessRuleException("La User Story " + userStoryId + " ne fait pas partie du sprint " + sprintId);
        }

        sprint.removeUserStory(userStory);
        return sprintBacklogRepository.save(sprint);
    }

    @Override
    public void delete(Long id) {
        SprintBacklog sprint = findById(id);
        // Les User Stories retournent dans le Product Backlog (elles ne sont pas supprimées).
        for (UserStory userStory : new ArrayList<>(sprint.getUserStories())) {
            sprint.removeUserStory(userStory);
        }
        sprintBacklogRepository.delete(sprint);
    }

    private void validate(SprintBacklog sprint) {
        if (sprint.getNom() == null || sprint.getNom().isBlank()) {
            throw new BusinessRuleException("Le nom du sprint est obligatoire");
        }
        LocalDate debut = sprint.getDateDebut();
        LocalDate fin = sprint.getDateFin();
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new BusinessRuleException("La date de fin du sprint ne peut pas précéder sa date de début");
        }
    }
}
