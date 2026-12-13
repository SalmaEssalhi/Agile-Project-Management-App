package com.agile.backlog.service.impl;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.ResourceNotFoundException;
import com.agile.backlog.model.ProductBacklog;
import com.agile.backlog.model.Project;
import com.agile.backlog.model.Role;
import com.agile.backlog.model.SprintBacklog;
import com.agile.backlog.model.UserStory;
import com.agile.backlog.repository.ProjectRepository;
import com.agile.backlog.repository.RoleRepository;
import com.agile.backlog.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private static final int NOM_MAX = 150;

    private final ProjectRepository projectRepository;
    private final RoleRepository roleRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, RoleRepository roleRepository) {
        this.projectRepository = projectRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public Project create(Project project) {
        validate(project.getNom(), project.getDateDebut(), project.getDateFin());
        project.setId(null);

        // Règle métier (note de l'UML) : chaque projet a un ProductBacklog avec un Epic par défaut.
        ProductBacklog backlog = new ProductBacklog();
        String nomBacklog = "Product Backlog - " + project.getNom();
        backlog.setNom(nomBacklog.length() > NOM_MAX ? nomBacklog.substring(0, NOM_MAX) : nomBacklog);
        backlog.setDescription("Product Backlog du projet " + project.getNom());
        backlog.ajouterEpicParDefaut();
        project.setProductBacklog(backlog);

        return projectRepository.save(project);
    }

    @Override
    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> findByUser(Long userId) {
        return roleRepository.findByUserId(userId).stream()
                .map(Role::getProject)
                .distinct()
                .toList();
    }

    @Override
    public Project update(Long id, Project data) {
        Project project = findById(id);
        validate(data.getNom(), data.getDateDebut(), data.getDateFin());

        project.setNom(data.getNom());
        project.setDescription(data.getDescription());
        project.setDateDebut(data.getDateDebut());
        project.setDateFin(data.getDateFin());
        return projectRepository.save(project);
    }

    @Override
    public void delete(Long id) {
        Project project = findById(id);

        // Les User Stories sont supprimées avec le Product Backlog : on les détache d'abord des sprints
        // pour ne pas violer la clé étrangère user_stories.sprint_backlog_id.
        for (SprintBacklog sprint : project.getSprintBacklogs()) {
            for (UserStory userStory : new ArrayList<>(sprint.getUserStories())) {
                sprint.removeUserStory(userStory);
            }
        }
        projectRepository.delete(project);
    }

    private void validate(String nom, LocalDate dateDebut, LocalDate dateFin) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessRuleException("Le nom du projet est obligatoire");
        }
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new BusinessRuleException("La date de fin du projet ne peut pas précéder sa date de début");
        }
    }
}
