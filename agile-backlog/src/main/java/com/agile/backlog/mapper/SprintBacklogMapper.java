package com.agile.backlog.mapper;

import com.agile.backlog.dto.SprintBacklogRequest;
import com.agile.backlog.dto.SprintBacklogResponse;
import com.agile.backlog.model.SprintBacklog;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SprintBacklogMapper {

    /** project est pose par le service (id dans l'URL). */
    public SprintBacklog toEntity(SprintBacklogRequest request) {
        SprintBacklog sprint = new SprintBacklog();
        updateEntity(sprint, request);
        return sprint;
    }

    public void updateEntity(SprintBacklog sprint, SprintBacklogRequest request) {
        sprint.setNom(request.nom());
        sprint.setObjectif(request.objectif());
        sprint.setDateDebut(request.dateDebut());
        sprint.setDateFin(request.dateFin());
    }

    public SprintBacklogResponse toResponse(SprintBacklog sprint) {
        Long projectId = sprint.getProject() != null ? sprint.getProject().getId() : null;
        return new SprintBacklogResponse(
                sprint.getId(), sprint.getNom(), sprint.getObjectif(),
                sprint.getDateDebut(), sprint.getDateFin(), projectId);
    }

    public List<SprintBacklogResponse> toResponseList(List<SprintBacklog> sprints) {
        return sprints.stream().map(this::toResponse).toList();
    }
}
