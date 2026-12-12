package com.agile.backlog.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "epics")
public class Epic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private boolean parDefaut = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    @OneToMany(mappedBy = "epic", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserStory> userStories = new ArrayList<>();

    public Epic() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isParDefaut() { return parDefaut; }
    public void setParDefaut(boolean parDefaut) { this.parDefaut = parDefaut; }

    public ProductBacklog getProductBacklog() { return productBacklog; }
    public void setProductBacklog(ProductBacklog productBacklog) { this.productBacklog = productBacklog; }

    public List<UserStory> getUserStories() { return userStories; }
    public void setUserStories(List<UserStory> userStories) { this.userStories = userStories; }

    public static final String TITRE_PAR_DEFAUT = "Epic par défaut";

    public void addUserStory(UserStory userStory) {
        userStories.add(userStory);
        userStory.setEpic(this);
    }

}
