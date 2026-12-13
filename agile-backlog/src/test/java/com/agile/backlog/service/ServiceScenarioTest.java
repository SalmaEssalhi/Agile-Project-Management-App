package com.agile.backlog.service;

import com.agile.backlog.exception.BusinessRuleException;
import com.agile.backlog.exception.DuplicateResourceException;
import com.agile.backlog.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import com.agile.backlog.exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tests d'intégration des services (H2 en mémoire, rollback automatique après chaque test). */
@SpringBootTest
@Transactional
class ServiceScenarioTest {

    @Autowired UserService userService;
    @Autowired ProjectService projectService;
    @Autowired RoleService roleService;
    @Autowired ProductBacklogService productBacklogService;
    @Autowired EpicService epicService;
    @Autowired UserStoryService userStoryService;
    @Autowired SprintBacklogService sprintBacklogService;
    @Autowired TaskService taskService;

    @PersistenceContext EntityManager em;

    // ------------------------------------------------------------ helpers

    private User newUser(String nom, String email) {
        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse("secret");
        return userService.create(u);
    }

    private Project newProject() {
        Project p = new Project();
        p.setNom("Projet Agile");
        p.setDateDebut(LocalDate.of(2026, 12, 1));
        p.setDateFin(LocalDate.of(2027, 3, 1));
        return projectService.create(p);
    }

    private UserStory story(String titre, Priority priorite, int valeur) {
        UserStory us = new UserStory();
        us.setTitre(titre);
        us.setPriorite(priorite);
        us.setValeurMetier(valeur);
        us.setStoryPoints(3);
        return us;
    }

    // ------------------------------------------------------------ tests

    @Test
    void creationProjet_creeProductBacklogEtEpicParDefaut() {
        Project project = newProject();

        ProductBacklog backlog = productBacklogService.findByProject(project.getId());
        List<Epic> epics = epicService.findByProductBacklog(backlog.getId());

        assertThat(epics).hasSize(1);
        assertThat(epics.get(0).isParDefaut()).isTrue();
    }

    @Test
    void userStorySansEpic_estRattacheeALEpicParDefaut() {
        Project project = newProject();

        UserStory us = userStoryService.create(project.getId(), null, story("Connexion", Priority.MUST_HAVE, 8));

        assertThat(us.getEpic().isParDefaut()).isTrue();
        assertThat(us.getStatut()).isEqualTo(Status.TO_DO);
    }

    @Test
    void productBacklog_esTrieParPrioriteMoSCoWPuisValeurDecroissante() {
        Project project = newProject();
        userStoryService.create(project.getId(), null, story("A", Priority.COULD_HAVE, 5));
        userStoryService.create(project.getId(), null, story("B", Priority.MUST_HAVE, 3));
        userStoryService.create(project.getId(), null, story("C", Priority.MUST_HAVE, 8));

        List<UserStory> tri = userStoryService.findByProject(project.getId());

        assertThat(tri).extracting(UserStory::getTitre).containsExactly("C", "B", "A");
    }

    @Test
    void emailDejaUtilise_leveDuplicateResourceException() {
        newUser("Alice", "alice@ensa.ma");

        User autre = new User();
        autre.setNom("Autre");
        autre.setEmail("alice@ensa.ma");
        autre.setMotDePasse("x");

        assertThatThrownBy(() -> userService.create(autre)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void epicParDefaut_nePeutPasEtreSupprime() {
        Project project = newProject();
        ProductBacklog backlog = productBacklogService.findByProject(project.getId());
        Long epicParDefautId = epicService.findByProductBacklog(backlog.getId()).get(0).getId();

        assertThatThrownBy(() -> epicService.delete(epicParDefautId)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void sprint_uneUserStoryNePeutEtreQueDansUnSeulSprint() {
        Project project = newProject();
        Long usId = userStoryService.create(project.getId(), null, story("Inscription", Priority.MUST_HAVE, 5)).getId();

        SprintBacklog s1 = new SprintBacklog();
        s1.setNom("Sprint 1");
        SprintBacklog s2 = new SprintBacklog();
        s2.setNom("Sprint 2");
        Long sprint1 = sprintBacklogService.create(project.getId(), s1).getId();
        Long sprint2 = sprintBacklogService.create(project.getId(), s2).getId();

        sprintBacklogService.addUserStory(sprint1, usId);

        assertThat(userStoryService.findBySprint(sprint1)).hasSize(1);
        assertThatThrownBy(() -> sprintBacklogService.addUserStory(sprint2, usId))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void task_seulUnDeveloppeurDuProjetPeutEtreAssigne() {
        Project project = newProject();
        User alice = newUser("Alice", "alice@ensa.ma");
        User bob = newUser("Bob", "bob@ensa.ma");
        roleService.assign(alice.getId(), project.getId(), RoleType.PRODUCT_OWNER);
        roleService.assign(bob.getId(), project.getId(), RoleType.DEVELOPPEUR);

        Long usId = userStoryService.create(project.getId(), null, story("Connexion", Priority.MUST_HAVE, 8)).getId();
        Task t = new Task();
        t.setTitre("Endpoint /login");
        Long taskId = taskService.create(usId, t).getId();

        assertThatThrownBy(() -> taskService.assign(taskId, alice.getId())).isInstanceOf(BusinessRuleException.class);
        assertThat(taskService.assign(taskId, bob.getId()).getAssignee().getId()).isEqualTo(bob.getId());
    }

    @Test
    void userStory_nePeutEtreDoneQueSiToutesLesTasksSontDone() {
        Project project = newProject();
        Long usId = userStoryService.create(project.getId(), null, story("Connexion", Priority.MUST_HAVE, 8)).getId();
        Task t = new Task();
        t.setTitre("Endpoint /login");
        Long taskId = taskService.create(usId, t).getId();

        em.flush();
        em.clear(); // recharge depuis la base, comme le ferait une vraie requête HTTP

        assertThatThrownBy(() -> userStoryService.changeStatus(usId, Status.DONE))
                .isInstanceOf(BusinessRuleException.class);

        taskService.changeStatus(taskId, Status.DONE);
        em.flush();
        em.clear();

        assertThat(userStoryService.changeStatus(usId, Status.DONE).getStatut()).isEqualTo(Status.DONE);
    }
    @Test
    void idInexistant_leveResourceNotFoundException() {
        assertThatThrownBy(() -> userService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> projectService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> epicService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> userStoryService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> sprintBacklogService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> taskService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void creerUneUserStoryDansUnProjetInexistant_leveResourceNotFoundException() {
        assertThatThrownBy(() -> userStoryService.create(999L, null, story("X", Priority.MUST_HAVE, 1)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}