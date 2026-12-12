package com.agile.backlog.mapper;

import com.agile.backlog.dto.ProjectRequest;
import com.agile.backlog.dto.ProjectResponse;
import com.agile.backlog.model.Project;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectRequest request) {
        Project project = new Project();
        updateEntity(project, request);
        return project;
    }

    public void updateEntity(Project project, ProjectRequest request) {
        project.setNom(request.nom());
        project.setDescription(request.description());
        project.setDateDebut(request.dateDebut());
        project.setDateFin(request.dateFin());
    }

    public ProjectResponse toResponse(Project project) {
        Long productBacklogId = project.getProductBacklog() != null
                ? project.getProductBacklog().getId() : null;
        return new ProjectResponse(
                project.getId(),
                project.getNom(),
                project.getDescription(),
                project.getDateDebut(),
                project.getDateFin(),
                productBacklogId);
    }

    public List<ProjectResponse> toResponseList(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }
}
