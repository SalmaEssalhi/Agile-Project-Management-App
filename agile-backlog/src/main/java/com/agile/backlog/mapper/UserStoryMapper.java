package com.agile.backlog.mapper;

import com.agile.backlog.dto.TaskResponse;
import com.agile.backlog.dto.UserStoryDetailResponse;
import com.agile.backlog.dto.UserStoryRequest;
import com.agile.backlog.dto.UserStoryResponse;
import com.agile.backlog.model.UserStory;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UserStoryMapper {

    private final TaskMapper taskMapper;

    public UserStoryMapper(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    /** epic est pose par le service (epicId de la requete, ou Epic par defaut). */
    public UserStory toEntity(UserStoryRequest request) {
        UserStory story = new UserStory();
        updateEntity(story, request);
        return story;
    }

    public void updateEntity(UserStory story, UserStoryRequest request) {
        story.setTitre(request.titre());
        story.setDescription(request.description());
        story.setCriteresAcceptation(request.criteresAcceptation());
        story.setStoryPoints(request.storyPoints());
        story.setValeurMetier(request.valeurMetier());
        if (request.priorite() != null) {
            story.setPriorite(request.priorite());
        }
        if (request.statut() != null) {
            story.setStatut(request.statut());
        }
    }

    public UserStoryResponse toResponse(UserStory story) {
        return new UserStoryResponse(
                story.getId(), story.getTitre(), story.getDescription(),
                story.getCriteresAcceptation(), story.getStoryPoints(), story.getValeurMetier(),
                story.getPriorite(), story.getStatut(),
                epicId(story), sprintId(story));
    }

    /** A appeler dans une transaction (service) : charge les tasks (relation LAZY). */
    public UserStoryDetailResponse toDetailResponse(UserStory story) {
        List<TaskResponse> tasks = taskMapper.toResponseList(story.getTasks());
        return new UserStoryDetailResponse(
                story.getId(), story.getTitre(), story.getDescription(),
                story.getCriteresAcceptation(), story.getStoryPoints(), story.getValeurMetier(),
                story.getPriorite(), story.getStatut(),
                epicId(story), sprintId(story), tasks);
    }

    public List<UserStoryResponse> toResponseList(List<UserStory> stories) {
        return stories.stream().map(this::toResponse).toList();
    }

    private Long epicId(UserStory story) {
        return story.getEpic() != null ? story.getEpic().getId() : null;
    }

    private Long sprintId(UserStory story) {
        return story.getSprintBacklog() != null ? story.getSprintBacklog().getId() : null;
    }
}
