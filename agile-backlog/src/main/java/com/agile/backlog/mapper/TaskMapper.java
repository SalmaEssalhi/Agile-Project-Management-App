package com.agile.backlog.mapper;

import com.agile.backlog.dto.TaskRequest;
import com.agile.backlog.dto.TaskResponse;
import com.agile.backlog.model.Status;
import com.agile.backlog.model.Task;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    /** userStory et assignee sont poses par le service (ils viennent de l'URL et de assigneeId). */
    public Task toEntity(TaskRequest request) {
        Task task = new Task();
        updateEntity(task, request);
        return task;
    }

    public void updateEntity(Task task, TaskRequest request) {
        task.setTitre(request.titre());
        task.setDescription(request.description());
        if (request.statut() != null) {
            task.setStatut(request.statut());
        }
    }

    public TaskResponse toResponse(Task task) {
        Long userStoryId = task.getUserStory() != null ? task.getUserStory().getId() : null;
        Long assigneeId = task.getAssignee() != null ? task.getAssignee().getId() : null;
        String assigneeNom = task.getAssignee() != null ? task.getAssignee().getNom() : null;
        return new TaskResponse(
                task.getId(), task.getTitre(), task.getDescription(), task.getStatut(),
                userStoryId, assigneeId, assigneeNom);
    }

    public List<TaskResponse> toResponseList(List<Task> tasks) {
        return tasks.stream().map(this::toResponse).toList();
    }
}
