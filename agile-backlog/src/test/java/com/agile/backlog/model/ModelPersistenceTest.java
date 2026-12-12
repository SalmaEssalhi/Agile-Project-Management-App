package com.agile.backlog.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.agile.backlog.repository.EpicRepository;
import com.agile.backlog.repository.ProjectRepository;
import com.agile.backlog.repository.TaskRepository;
import com.agile.backlog.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/** Verifie que le modele (entites + relations) correspond au diagramme UML. */
@DataJpaTest
class ModelPersistenceTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private EpicRepository epicRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void persisteLeGrapheComplet() {
        User dev = new User();
        dev.setNom("Alice");
        dev.setEmail("alice@example.com");
        dev.setMotDePasse("secret");
        userRepository.save(dev);

        ProductBacklog pb = new ProductBacklog();
        pb.setNom("Product Backlog");
        Epic defaut = pb.ajouterEpicParDefaut();

        UserStory us = new UserStory();
        us.setTitre("En tant qu'utilisateur, je veux me connecter");
        defaut.addUserStory(us);

        Task task = new Task();
        task.setTitre("Creer l'ecran de login");
        task.setAssignee(dev);
        us.addTask(task);

        Project project = new Project();
        project.setNom("Projet demo");
        project.setProductBacklog(pb);

        Role role = new Role();
        role.setType(RoleType.DEVELOPPEUR);
        role.setUser(dev);
        project.addMembre(role);

        projectRepository.saveAndFlush(project);

        assertThat(epicRepository.findByProductBacklogIdAndParDefautTrue(pb.getId())).isPresent();
        assertThat(taskRepository.findByUserStoryId(us.getId())).hasSize(1);
        assertThat(taskRepository.findByAssigneeId(dev.getId())).hasSize(1);
        assertThat(us.getStatut()).isEqualTo(Status.TO_DO);
    }
}
