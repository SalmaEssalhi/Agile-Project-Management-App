package com.agile.backlog.service;

import com.agile.backlog.model.Status;
import com.agile.backlog.model.UserStory;

import java.util.List;

public interface UserStoryService {

    /** epicId peut être null : la User Story est alors rattachée à l'Epic par défaut du projet. */
    UserStory create(Long projectId, Long epicId, UserStory userStory);

    UserStory findById(Long id);

    List<UserStory> findByEpic(Long epicId);

    /** Product Backlog du projet, trié par priorité MoSCoW puis par valeur métier décroissante. */
    List<UserStory> findByProject(Long projectId);

    List<UserStory> findBySprint(Long sprintBacklogId);

    UserStory update(Long id, UserStory data);

    UserStory changeStatus(Long id, Status statut);

    UserStory moveToEpic(Long id, Long epicId);

    void delete(Long id);
}
