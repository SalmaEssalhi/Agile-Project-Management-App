package com.agile.backlog.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.agile.backlog.dto.TaskRequest;
import com.agile.backlog.dto.TaskResponse;
import com.agile.backlog.dto.UserRequest;
import com.agile.backlog.dto.UserStoryDetailResponse;
import com.agile.backlog.dto.UserStoryRequest;
import com.agile.backlog.dto.UserStoryResponse;
import com.agile.backlog.model.Epic;
import com.agile.backlog.model.Priority;
import com.agile.backlog.model.SprintBacklog;
import com.agile.backlog.model.Status;
import com.agile.backlog.model.Task;
import com.agile.backlog.model.User;
import com.agile.backlog.model.UserStory;
import org.junit.jupiter.api.Test;

/** Tests unitaires purs (sans Spring, sans base de donnees). */
class MapperTest {

    private final TaskMapper taskMapper = new TaskMapper();
    private final UserStoryMapper userStoryMapper = new UserStoryMapper(taskMapper);
    private final UserMapper userMapper = new UserMapper();

    @Test
    void userStoryParDefautEstShouldHaveEtToDo() {
        UserStoryRequest request = new UserStoryRequest(
                "Se connecter", "desc", "criteres", 5, 8, null, null, null);

        UserStory story = userStoryMapper.toEntity(request);

        assertThat(story.getPriorite()).isEqualTo(Priority.SHOULD_HAVE);
        assertThat(story.getStatut()).isEqualTo(Status.TO_DO);
        assertThat(story.getStoryPoints()).isEqualTo(5);
        assertThat(story.getValeurMetier()).isEqualTo(8);
    }

    @Test
    void userStoryRespecteLaPrioriteEtLeStatutFournis() {
        UserStoryRequest request = new UserStoryRequest(
                "US", null, null, 3, 5, Priority.MUST_HAVE, Status.IN_PROGRESS, null);

        UserStory story = userStoryMapper.toEntity(request);

        assertThat(story.getPriorite()).isEqualTo(Priority.MUST_HAVE);
        assertThat(story.getStatut()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void userStoryResponseContientLesIdsDeEpicEtSprint() {
        Epic epic = new Epic();
        epic.setId(10L);
        SprintBacklog sprint = new SprintBacklog();
        sprint.setId(20L);
        UserStory story = new UserStory();
        story.setId(1L);
        story.setTitre("US");
        story.setEpic(epic);
        story.setSprintBacklog(sprint);

        UserStoryResponse response = userStoryMapper.toResponse(story);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.epicId()).isEqualTo(10L);
        assertThat(response.sprintBacklogId()).isEqualTo(20L);
    }

    @Test
    void userStoryDetailContientLesTasks() {
        UserStory story = new UserStory();
        story.setId(1L);
        Task task = new Task();
        task.setId(7L);
        task.setTitre("Creer l'ecran");
        story.addTask(task);

        UserStoryDetailResponse detail = userStoryMapper.toDetailResponse(story);

        assertThat(detail.tasks()).hasSize(1);
        assertThat(detail.tasks().get(0).titre()).isEqualTo("Creer l'ecran");
        assertThat(detail.tasks().get(0).userStoryId()).isEqualTo(1L);
    }

    @Test
    void taskResponseContientLAssigne() {
        User dev = new User();
        dev.setId(3L);
        dev.setNom("Alice");
        Task task = new Task();
        task.setTitre("T");
        task.setAssignee(dev);

        TaskResponse response = taskMapper.toResponse(task);

        assertThat(response.assigneeId()).isEqualTo(3L);
        assertThat(response.assigneeNom()).isEqualTo("Alice");
        assertThat(response.statut()).isEqualTo(Status.TO_DO);
    }

    @Test
    void taskStatutParDefautSiAbsent() {
        Task task = taskMapper.toEntity(new TaskRequest("T", null, null, null));

        assertThat(task.getStatut()).isEqualTo(Status.TO_DO);
    }

    @Test
    void userResponseNExposePasLeMotDePasse() {
        User user = userMapper.toEntity(new UserRequest("Alice", "alice@example.com", "motdepasse1"));
        user.setId(1L);

        assertThat(userMapper.toResponse(user).toString()).doesNotContain("motdepasse1");
    }
}
