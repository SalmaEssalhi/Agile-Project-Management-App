package com.agile.backlog.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_backlogs")
public class ProductBacklog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 2000)
    private String description;

    @OneToOne(mappedBy = "productBacklog", fetch = FetchType.LAZY)
    private Project project;

    @OneToMany(mappedBy = "productBacklog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Epic> epics = new ArrayList<>();

    public ProductBacklog() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public List<Epic> getEpics() { return epics; }
    public void setEpics(List<Epic> epics) { this.epics = epics; }

    public void addEpic(Epic epic) {
        epics.add(epic);
        epic.setProductBacklog(this);
    }

    /**
     * Regle metier (note de l'UML) : chaque ProductBacklog possede un Epic par defaut
     * (parDefaut = true). Cette methode le cree s'il n'existe pas encore ;
     * elle sera appelee par le service lors de la creation d'un projet.
     */
    public Epic ajouterEpicParDefaut() {
        for (Epic e : epics) {
            if (e.isParDefaut()) {
                return e;
            }
        }
        Epic defaut = new Epic();
        defaut.setTitre(Epic.TITRE_PAR_DEFAUT);
        defaut.setDescription("Epic cree automatiquement pour les User Stories sans Epic.");
        defaut.setParDefaut(true);
        addEpic(defaut);
        return defaut;
    }

}
