package com.agile.backlog.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 2000)
    private String description;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Role> membres = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SprintBacklog> sprintBacklogs = new ArrayList<>();

    public Project() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public ProductBacklog getProductBacklog() { return productBacklog; }

    public List<Role> getMembres() { return membres; }
    public void setMembres(List<Role> membres) { this.membres = membres; }

    public List<SprintBacklog> getSprintBacklogs() { return sprintBacklogs; }
    public void setSprintBacklogs(List<SprintBacklog> sprintBacklogs) { this.sprintBacklogs = sprintBacklogs; }

    public void setProductBacklog(ProductBacklog productBacklog) {
        this.productBacklog = productBacklog;
        if (productBacklog != null) {
            productBacklog.setProject(this);
        }
    }

    public void addMembre(Role role) {
        membres.add(role);
        role.setProject(this);
    }

    public void addSprintBacklog(SprintBacklog sprint) {
        sprintBacklogs.add(sprint);
        sprint.setProject(this);
    }

}
