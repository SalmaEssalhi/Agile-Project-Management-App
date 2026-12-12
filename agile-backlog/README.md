# agile-backlog

Application de gestion de projets Agile (Scrum) - Spring Boot 3 / Java 17 / Maven.

## Etat d'avancement (cahier des charges, sections 1 a 6)

- [x] 5. Architecture technique : `pom.xml`, `application.properties`, `BacklogApplication`
- [x] 6. Modele de donnees (diagramme UML) : package `model` (entites + enums) et `repository`
- [ ] Packages `service`, `dto`, `mapper`, `controller`, `exception` : a faire (etapes suivantes)
- [ ] 7. Securite / utilisateurs (Spring Security + JWT)

## Lancer

```bash
mvn test            # verifie le mapping JPA (ModelPersistenceTest)
mvn spring-boot:run # H2 en memoire, console : http://localhost:8080/h2-console
```

Pour PostgreSQL ou MySQL, voir les blocs commentes dans `application.properties`.

## Modele

User 1--0..* Role 0..*--1 Project (Role porte un RoleType)
Project 1--1 ProductBacklog 1--0..* Epic 1--0..* UserStory 1--0..* Task
Project 1--0..* SprintBacklog 1--0..* UserStory ; Task 0..*--0..1 User (assignee)

Regle metier : `ProductBacklog.ajouterEpicParDefaut()` cree l'Epic par defaut
(parDefaut = true) ; le service l'appellera a la creation d'un projet.
