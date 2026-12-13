package com.agile.backlog.mapper;

import com.agile.backlog.dto.EpicRequest;
import com.agile.backlog.dto.EpicResponse;
import com.agile.backlog.model.Epic;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class EpicMapper {

    /** parDefaut reste a false : seul ProductBacklog.ajouterEpicParDefaut() cree l'Epic par defaut. */
    public Epic toEntity(EpicRequest request) {
        Epic epic = new Epic();
        updateEntity(epic, request);
        return epic;
    }

    public void updateEntity(Epic epic, EpicRequest request) {
        epic.setTitre(request.titre());
        epic.setDescription(request.description());
    }

    public EpicResponse toResponse(Epic epic) {
        Long backlogId = epic.getProductBacklog() != null ? epic.getProductBacklog().getId() : null;
        return new EpicResponse(
                epic.getId(), epic.getTitre(), epic.getDescription(), epic.isParDefaut(), backlogId);
    }

    public List<EpicResponse> toResponseList(List<Epic> epics) {
        return epics.stream().map(this::toResponse).toList();
    }
}
