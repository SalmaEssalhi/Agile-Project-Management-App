package com.agile.backlog.repository;

import com.agile.backlog.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {

    List<SprintBacklog> findByProjectId(Long projectId);
}
