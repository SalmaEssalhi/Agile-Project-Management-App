package com.agile.backlog.service;

import com.agile.backlog.model.Project;

import java.util.List;

public interface ProjectService {

    /** Crée le projet, son ProductBacklog et l'Epic par défaut. */
    Project create(Project project);

    Project findById(Long id);

    List<Project> findAll();

    /** Projets dont l'utilisateur est membre (via ses rôles). */
    List<Project> findByUser(Long userId);

    Project update(Long id, Project data);

    void delete(Long id);
}
