package com.agile.backlog.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_stories")
public class UserStory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String criteresAcceptation;

    private Integer storyPoints;

    private Integer valeurMetier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priorite = Priority.SHOULD_HAVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status statut = Status.TO_DO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_backlog_id")
    private SprintBacklog sprintBacklog;

    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    public UserStory() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCriteresAcceptation() { return criteresAcceptation; }
    public void setCriteresAcceptation(String criteresAcceptation) { this.criteresAcceptation = criteresAcceptation; }

    public Integer getStoryPoints() { return storyPoints; }
    public void setStoryPoints(Integer storyPoints) { this.storyPoints = storyPoints; }

    public Integer getValeurMetier() { return valeurMetier; }
    public void setValeurMetier(Integer valeurMetier) { this.valeurMetier = valeurMetier; }

    public Priority getPriorite() { return priorite; }
    public void setPriorite(Priority priorite) { this.priorite = priorite; }

    public Status getStatut() { return statut; }
    public void setStatut(Status statut) { this.statut = statut; }

    public Epic getEpic() { return epic; }
    public void setEpic(Epic epic) { this.epic = epic; }

    public SprintBacklog getSprintBacklog() { return sprintBacklog; }
    public void setSprintBacklog(SprintBacklog sprintBacklog) { this.sprintBacklog = sprintBacklog; }

    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }

    public void addTask(Task task) {
        tasks.add(task);
        task.setUserStory(this);
    }

}
