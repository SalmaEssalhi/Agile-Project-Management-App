package com.agile.backlog.repository;

import com.agile.backlog.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findByEpicProductBacklogId(Long productBacklogId);

    List<UserStory> findBySprintBacklogId(Long sprintBacklogId);

    List<UserStory> findByEpicProductBacklogIdAndStatut(Long productBacklogId, Status statut);

    List<UserStory> findByEpicProductBacklogIdOrderByPrioriteAsc(Long productBacklogId);
}
